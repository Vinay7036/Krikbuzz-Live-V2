
import { useEffect, useState } from 'react'
import './App.css'

function App() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [token, setToken] = useState(localStorage.getItem('krikbuzz_token') || '')
  const [match, setMatch] = useState(null)
  const [scoreboard, setScoreboard] = useState(null)
  const [commentary, setCommentary] = useState([])
  const [leaderboard, setLeaderboard] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [leaderboardLoading, setLeaderboardLoading] = useState(false)

  const [predictionOver, setPredictionOver] = useState('2')
  const [predictionBucket, setPredictionBucket] = useState('0-5')
  const [predictionMessage, setPredictionMessage] = useState('')
  const [predictionLoading, setPredictionLoading] = useState(false)

  const [myPredictions, setMyPredictions] = useState([])
  const [myPredictionsLoading, setMyPredictionsLoading] = useState(false)

  const [chatMessages, setChatMessages] = useState([])
  const [chatText, setChatText] = useState('')
  const [chatLoading, setChatLoading] = useState(false)
  const [chatSending, setChatSending] = useState(false)
  const [chatError, setChatError] = useState('')
  const [chatNotice, setChatNotice] = useState('')

  const [askQuestion, setAskQuestion] = useState('')
  const [askAnswer, setAskAnswer] = useState('')
  const [askError, setAskError] = useState('')
  const [askLoading, setAskLoading] = useState(false)

  async function login(event) {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
      })

      if (!response.ok) {
        throw new Error('Login failed. Check your email and password.')
      }

      const data = await response.json()
      localStorage.setItem('krikbuzz_token', data.token)
      setToken(data.token)
      setPassword('')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function loadLeaderboard(matchId, authToken) {
    setLeaderboardLoading(true)

    try {
      const response = await fetch(`/api/matches/${matchId}/leaderboard`, {
        headers: { Authorization: `Bearer ${authToken}` },
      })

      if (!response.ok) throw new Error('Could not load leaderboard.')

      const data = await response.json()
      setLeaderboard(Array.isArray(data) ? data : data.value || [])
    } catch (err) {
      console.error('Leaderboard error:', err)
    } finally {
      setLeaderboardLoading(false)
    }
  }

  async function loadMyPredictions(matchId, authToken) {
    setMyPredictionsLoading(true)

    try {
      const response = await fetch(`/api/matches/${matchId}/predictions`, {
        headers: { Authorization: `Bearer ${authToken}` },
      })

      if (!response.ok) throw new Error('Could not load your predictions.')

      const data = await response.json()
      setMyPredictions(Array.isArray(data) ? data : [])
    } catch (err) {
      console.error('My predictions error:', err)
    } finally {
      setMyPredictionsLoading(false)
    }
  }

  async function loadChatHistory(matchId, authToken) {
    setChatLoading(true)
    setChatError('')

    try {
      const response = await fetch(`/api/matches/${matchId}/chat`, {
        headers: { Authorization: `Bearer ${authToken}` },
      })

      if (!response.ok) throw new Error('Could not load chat messages.')

      const data = await response.json()
      setChatMessages(Array.isArray(data) ? data : [])
    } catch (err) {
      setChatError(err.message)
    } finally {
      setChatLoading(false)
    }
  }

  async function sendChatMessage(event) {
    event.preventDefault()

    if (!match || !token || !chatText.trim() || chatSending) return

    setChatSending(true)
    setChatError('')
    setChatNotice('')

    try {
      const response = await fetch(`/api/matches/${match.id}/chat`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ text: chatText.trim() }),
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(
          errorData.message || `Message failed (${response.status})`
        )
      }

      const savedMessage = await response.json()

      setChatMessages(previous => [
        ...previous.filter(item => item.id !== savedMessage.id),
        savedMessage,
      ].slice(-50))

      setChatText('')
      setChatNotice('Message sent successfully.')
    } catch (err) {
      setChatError(err.message)
    } finally {
      setChatSending(false)
    }
  }

  async function submitPrediction(event) {
    event.preventDefault()

    if (!match || !token) return

    setPredictionLoading(true)
    setPredictionMessage('')

    try {
      const response = await fetch(`/api/matches/${match.id}/predictions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          innings: 1,
          over: Number(predictionOver),
          bucket: predictionBucket,
        }),
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(
          errorData.message || `Prediction failed (${response.status})`
        )
      }

      await response.json()
      setPredictionMessage('Prediction submitted successfully!')

      await Promise.all([
        loadLeaderboard(match.id, token),
        loadMyPredictions(match.id, token),
      ])
    } catch (err) {
      setPredictionMessage(err.message)
    } finally {
      setPredictionLoading(false)
    }
  }

  async function handleAskQuestion(event) {
    event.preventDefault()

    if (!match || !token || !askQuestion.trim() || askLoading) return

    setAskLoading(true)
    setAskAnswer('')
    setAskError('')

    try {
      const response = await fetch(`/api/matches/${match.id}/ask`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          question: askQuestion.trim(),
        }),
      })

      const data = await response.json().catch(() => ({}))

      if (!response.ok) {
        throw new Error(
          data.message || data.error || `Question failed (${response.status})`
        )
      }

      setAskAnswer(data.answer || 'No answer received.')
    } catch (err) {
      setAskError(err.message || 'Unable to get an answer.')
    } finally {
      setAskLoading(false)
    }
  }

  useEffect(() => {
    if (!token) return

    async function loadMatchData() {
      try {
        const response = await fetch('/api/matches', {
          headers: { Authorization: `Bearer ${token}` },
        })

        if (response.status === 401 || response.status === 403) {
          throw new Error('Session expired. Please log in again.')
        }

        if (!response.ok) throw new Error('Could not load matches.')

        const matches = await response.json()
        const currentMatch =
          matches.find(item => item.status === 'LIVE') || matches[0]

        if (!currentMatch) {
          setMatch(null)
          return
        }

        setMatch(currentMatch)

        const headers = { Authorization: `Bearer ${token}` }

        const [scoreResponse, commentaryResponse] = await Promise.all([
          fetch(`/api/matches/${currentMatch.id}/scoreboard?innings=1`, { headers }),
          fetch(`/api/matches/${currentMatch.id}/commentary`, { headers }),
        ])

        if (scoreResponse.ok) {
          setScoreboard(await scoreResponse.json())
        }

        if (commentaryResponse.ok) {
          setCommentary(await commentaryResponse.json())
        }

        await Promise.all([
          loadLeaderboard(currentMatch.id, token),
          loadMyPredictions(currentMatch.id, token),
          loadChatHistory(currentMatch.id, token),
        ])
      } catch (err) {
        setError(err.message)
      }
    }

    loadMatchData()
  }, [token])

  useEffect(() => {
    if (!token || !match) return

    const protocol =
      window.location.protocol === 'https:' ? 'wss:' : 'ws:'

    const socket = new WebSocket(
      `${protocol}//${window.location.host}/ws?matchId=${match.id}&since=0`
    )

    socket.onmessage = async (event) => {
      try {
        const message = JSON.parse(event.data)

        if (message.type === 'ball') {
          const headers = { Authorization: `Bearer ${token}` }

          const [scoreResponse, commentaryResponse] = await Promise.all([
            fetch(`/api/matches/${match.id}/scoreboard?innings=1`, { headers }),
            fetch(`/api/matches/${match.id}/commentary`, { headers }),
          ])

          if (scoreResponse.ok) {
            setScoreboard(await scoreResponse.json())
          }

          if (commentaryResponse.ok) {
            setCommentary(await commentaryResponse.json())
          }

          await Promise.all([
            loadLeaderboard(match.id, token),
            loadMyPredictions(match.id, token),
          ])
        }
      } catch (err) {
        console.error('Live update error:', err)
      }
    }

    socket.onerror = (event) => {
      console.error('WebSocket connection error:', event)
    }

    return () => socket.close()
  }, [token, match])

  function logout() {
    localStorage.removeItem('krikbuzz_token')
    setToken('')
    setMatch(null)
    setScoreboard(null)
    setCommentary([])
    setLeaderboard([])
    setMyPredictions([])
    setChatMessages([])
    setChatText('')
    setChatError('')
    setChatNotice('')
    setAskQuestion('')
    setAskAnswer('')
    setAskError('')
    setError('')
    setPredictionMessage('')
  }

  function formatChatTime(dateValue) {
    return new Date(dateValue).toLocaleTimeString([], {
      hour: '2-digit',
      minute: '2-digit',
    })
  }

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="brand-icon">🏏</span>
          <span>KRIK<span className="brand-highlight">BUZZ</span></span>
          <span className="live-tag">LIVE</span>
        </div>

        <nav>
          <a className="active" href="#home">Home</a>
          <a href="#matches">Matches</a>
          <a href="#commentary">Commentary</a>
          <a href="#leaderboard">Leaderboard</a>
          <a href="#chat">Fan Chat</a>
          <a href="#ask-match">Ask Match</a>
        </nav>

        {token
          ? <button className="login-btn" onClick={logout}>Logout</button>
          : <a className="login-btn" href="#login">Login</a>}
      </header>

      <main className="main-content" id="home">
        <section className="welcome">
          <div>
            <p className="eyebrow">YOUR CRICKET. YOUR MOMENT.</p>
            <h1>Every ball.<br /><span>Every moment.</span></h1>
            <p className="welcome-text">
              Follow the action, track every delivery and experience
              cricket like never before.
            </p>
          </div>
          <div className="cricket-art">🏏</div>
        </section>

        {!token && (
          <section className="panel" id="login">
            <h2>Login to Krikbuzz Live</h2>
            <form onSubmit={login}>
              <input
                type="email"
                placeholder="Email address"
                value={email}
                onChange={event => setEmail(event.target.value)}
                required
              />
              <input
                type="password"
                placeholder="Password"
                value={password}
                onChange={event => setPassword(event.target.value)}
                required
              />
              <button className="login-btn" type="submit" disabled={loading}>
                {loading ? 'Logging in...' : 'Login'}
              </button>
            </form>
            {error && <p>{error}</p>}
          </section>
        )}

        <div className="section-heading" id="matches">
          <div>
            <p className="eyebrow">MATCH CENTRE</p>
            <h2>Featured Match</h2>
          </div>
          {match && <span className="live-tag">● {match.status}</span>}
        </div>

        <section className="match-card">
          {match ? (
            <>
              <div className="match-info">
                <span>INTERNATIONAL CRICKET</span>
                <span>{match.venue}</span>
              </div>

              <div className="teams">
                <div className="team">
                  <div className="team-flag">🇮🇳</div>
                  <h3>{match.teamA}</h3>
                </div>

                <div className="versus">
                  <span>VS</span>
                  <small>{match.status}</small>
                </div>

                <div className="team">
                  <div className="team-flag">🇦🇺</div>
                  <h3>{match.teamB}</h3>
                </div>
              </div>

              <div className="score-area">
                <p className="score-label">LIVE SCORE · INNINGS 1</p>
                <h2>
                  {scoreboard
                    ? `${scoreboard.runs} / ${scoreboard.wickets}`
                    : '-- / --'}
                </h2>
                <p>
                  Overs: {scoreboard?.overs ?? '--'} |
                  Legal balls: {scoreboard?.legalBalls ?? '--'}
                </p>
                <p className="score-note">
                  {scoreboard
                    ? 'Score loaded from match data.'
                    : 'Score not available yet.'}
                </p>
              </div>
            </>
          ) : (
            <p className="empty-state">
              {token ? 'No matches available.' : 'Login to view live match data.'}
            </p>
          )}
        </section>

        <section className="dashboard-grid">
          <div className="panel" id="commentary">
            <div className="panel-heading">
              <h2>Ball-by-ball Commentary</h2>
              <span className="live-tag">LIVE</span>
            </div>

            {commentary.length > 0
              ? commentary.map(item => (
                  <p key={item.id}>
                    <strong>{item.overNumber}.{item.ballNumber}</strong>
                    {' — '}{item.text}
                  </p>
                ))
              : <p className="empty-state">
                  Commentary will appear here when deliveries are recorded.
                </p>}
          </div>

          <div className="panel" id="leaderboard">
            <div className="panel-heading">
              <h2>Fan Leaderboard</h2>
              <span>🏆</span>
            </div>

            {leaderboardLoading && leaderboard.length === 0 ? (
              <p className="empty-state">Loading leaderboard...</p>
            ) : leaderboard.length > 0 ? (
              leaderboard.map((player, index) => (
                <div className="leaderboard-entry" key={player.userId}>
                  <strong>#{index + 1}</strong>
                  <span>{player.name}</span>
                  <strong>{player.points} pts</strong>
                </div>
              ))
            ) : (
              <p className="empty-state">
                No leaderboard entries yet. Make a prediction to earn points!
              </p>
            )}
          </div>
        </section>

        <section className="panel" id="predictions">
          <div className="panel-heading">
            <h2>🏏 Predict the Over</h2>
          </div>

          {!token ? (
            <p className="empty-state">Login to make predictions.</p>
          ) : (
            <form onSubmit={submitPrediction}>
              <label htmlFor="prediction-over">Select Over (0-based number)</label>
              <input
                id="prediction-over"
                type="number"
                min="0"
                value={predictionOver}
                onChange={event => setPredictionOver(event.target.value)}
                required
              />

              <label htmlFor="prediction-bucket">Predict Total Runs</label>
              <select
                id="prediction-bucket"
                value={predictionBucket}
                onChange={event => setPredictionBucket(event.target.value)}
              >
                <option value="0-5">0–5 runs</option>
                <option value="6-10">6–10 runs</option>
                <option value="11+">11+ runs</option>
              </select>

              <button
                className="login-btn"
                type="submit"
                disabled={predictionLoading}
              >
                {predictionLoading ? 'Submitting...' : 'Submit Prediction'}
              </button>

              {predictionMessage && (
                <p role="status">{predictionMessage}</p>
              )}
            </form>
          )}
        </section>

        <section className="panel" id="my-predictions">
          <div className="panel-heading">
            <h2>📋 My Predictions</h2>
          </div>

          {!token ? (
            <p className="empty-state">Login to view your predictions.</p>
          ) : myPredictionsLoading && myPredictions.length === 0 ? (
            <p className="empty-state">Loading your predictions...</p>
          ) : myPredictions.length > 0 ? (
            myPredictions.map(prediction => (
              <div className="leaderboard-entry" key={prediction.id}>
                <strong>Over {prediction.overNumber + 1}</strong>
                <span>{prediction.bucket} runs</span>
                <strong>{prediction.points} pts</strong>
              </div>
            ))
          ) : (
            <p className="empty-state">
              You haven't made any predictions yet.
            </p>
          )}
        </section>

        <section className="panel" id="chat">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">COMMUNITY</p>
              <h2>💬 Fan Chat</h2>
            </div>
            <span className="live-tag">LIVE CHAT</span>
          </div>

          {!token ? (
            <p className="empty-state">Login to join the conversation.</p>
          ) : (
            <>
              <div
                className="chat-messages"
                aria-live="polite"
                aria-label="Chat messages"
              >
                {chatLoading ? (
                  <p className="empty-state">Loading messages...</p>
                ) : chatMessages.length > 0 ? (
                  chatMessages.map(message => (
                    <div className="chat-message" key={message.id}>
                      <div className="chat-message-header">
                        <strong>{message.userName}</strong>
                        <span>{formatChatTime(message.createdAt)}</span>
                      </div>
                      <p>{message.text}</p>
                    </div>
                  ))
                ) : (
                  <p className="empty-state">
                    No messages yet. Start the conversation!
                  </p>
                )}
              </div>

              <form className="chat-form" onSubmit={sendChatMessage}>
                <label htmlFor="chat-message-input">Your message</label>
                <textarea
                  id="chat-message-input"
                  value={chatText}
                  onChange={event => setChatText(event.target.value)}
                  placeholder="Share your thoughts about the match..."
                  maxLength={500}
                  rows={3}
                  required
                />

                <div className="chat-form-footer">
                  <span>{chatText.length}/500</span>
                  <button
                    className="login-btn"
                    type="submit"
                    disabled={chatSending || !chatText.trim()}
                  >
                    {chatSending ? 'Sending...' : 'Send Message'}
                  </button>
                </div>
              </form>

              {chatError && <p role="alert">{chatError}</p>}
              {chatNotice && <p role="status">{chatNotice}</p>}
              <p className="empty-state">
                Community guideline: Be respectful. Maximum 5 messages per 10 seconds.
              </p>
            </>
          )}
        </section>

        <section className="panel" id="ask-match">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">MATCH INSIGHTS</p>
              <h2>✦ Ask the Match</h2>
            </div>
          </div>

          {!token ? (
            <p className="empty-state">Login to ask questions about the match.</p>
          ) : !match ? (
            <p className="empty-state">No match is currently available.</p>
          ) : (
            <>
              <p>
                Ask a question about the match. Answers are based on stored match data.
              </p>

              <form onSubmit={handleAskQuestion}>
                <label htmlFor="ask-question-input">Your question</label>
                <textarea
                  id="ask-question-input"
                  value={askQuestion}
                  onChange={event => {
                    setAskQuestion(event.target.value)
                    setAskError('')
                  }}
                  placeholder="Example: What is the current score?"
                  maxLength={300}
                  rows={3}
                  required
                />

                <div className="chat-form-footer">
                  <span>{askQuestion.length}/300</span>
                  <button
                    className="login-btn"
                    type="submit"
                    disabled={askLoading || !askQuestion.trim()}
                  >
                    {askLoading ? 'Getting answer...' : 'Ask Question'}
                  </button>
                </div>
              </form>

              {askError && <p role="alert">{askError}</p>}

              {askAnswer && (
                <div className="chat-message" role="status" aria-live="polite">
                  <strong>Match Assistant</strong>
                  <p>{askAnswer}</p>
                </div>
              )}
            </>
          )}
        </section>

        {error && token && <p className="empty-state">{error}</p>}
      </main>

      <footer>
        <p>© 2026 Krikbuzz Live. Built for cricket fans.</p>
      </footer>
    </div>
  )
}

export default App
