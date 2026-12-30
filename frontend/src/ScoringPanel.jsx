
import { useState } from 'react'

function ScoringPanel({ match, onBallRecorded }) {
  const [innings, setInnings] = useState('1')
  const [extraType, setExtraType] = useState('NORMAL')
  const [runs, setRuns] = useState(0)
  const [extraRuns, setExtraRuns] = useState(0)
  const [wicket, setWicket] = useState(false)
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  if (!match) return null

  const isWide = extraType === 'WIDE'
  const isNoBall = extraType === 'NO_BALL'
  const isBye = extraType === 'BYE' || extraType === 'LEG_BYE'

  const batterRuns = isWide || isBye ? 0 : Number(runs)
  const extras = Number(extraRuns || 0)
  const totalRuns = batterRuns + extras

  function changeType(type) {
    setExtraType(type)
    setRuns(0)
    setExtraRuns(type === 'NORMAL' ? 0 : 1)
    setWicket(false)
    setMessage('')
    setError('')
  }

  async function recordDelivery(event) {
    event.preventDefault()

    if (loading) return

    setLoading(true)
    setMessage('')
    setError('')

    try {
      const response = await fetch(`/api/matches/${match.id}/balls`, {
        method: 'POST',
        credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          innings: Number(innings),
          runs: batterRuns,
          extraType,
          extraRuns: extras,
          wicket,
        }),
      })

      const data = await response.json().catch(() => ({}))

      if (!response.ok) {
        throw new Error(
          data.message || data.error || `Scoring failed (${response.status})`
        )
      }

      setMessage(
        `Recorded successfully! ${data.totalRuns} run(s) added.`
      )

      setRuns(0)
      setExtraRuns(extraType === 'NORMAL' ? 0 : 1)
      setWicket(false)

      if (onBallRecorded) {
        await onBallRecorded()
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="panel scoring-panel" id="live-scoring">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">MATCH CONTROL</p>
          <h2>Live Scoring Panel</h2>
        </div>
        <span className="live-tag">SCORER</span>
      </div>

      <form onSubmit={recordDelivery}>
        <label htmlFor="scoring-innings">Select innings</label>
        <select
          id="scoring-innings"
          value={innings}
          onChange={event => setInnings(event.target.value)}
        >
          <option value="1">1st Innings</option>
          <option value="2">2nd Innings</option>
        </select>

        <label>Delivery type</label>
        <div className="scoring-types">
          {['NORMAL', 'WIDE', 'NO_BALL', 'BYE', 'LEG_BYE'].map(type => (
            <button
              key={type}
              type="button"
              className={
                extraType === type
                  ? 'scoring-choice selected'
                  : 'scoring-choice'
              }
              onClick={() => changeType(type)}
            >
              {type.replace('_', ' ')}
            </button>
          ))}
        </div>

        {!isWide && !isBye && (
          <>
            <label>Batter runs</label>
            <div className="run-buttons">
              {[0, 1, 2, 3, 4, 6].map(value => (
                <button
                  key={value}
                  type="button"
                  className={
                    runs === value ? 'run-choice selected' : 'run-choice'
                  }
                  onClick={() => setRuns(value)}
                >
                  {value}
                </button>
              ))}
            </div>
          </>
        )}

        {extraType !== 'NORMAL' && (
          <>
            <label htmlFor="scoring-extras">Extra runs</label>
            <input
              id="scoring-extras"
              type="number"
              min="1"
              max="100"
              value={extraRuns}
              onChange={event => setExtraRuns(event.target.value)}
              required
            />
            {isNoBall && (
              <p className="score-note">
                Include the automatic 1-run no-ball penalty.
              </p>
            )}
            {isWide && (
              <p className="score-note">
                Include the automatic 1-run wide penalty.
              </p>
            )}
          </>
        )}

        <label className="wicket-option">
          <input
            type="checkbox"
            checked={wicket}
            onChange={event => setWicket(event.target.checked)}
          />
          Wicket
        </label>

        <div className="scoring-breakdown">
          <div>
            <span>Batter runs</span>
            <strong>{batterRuns}</strong>
          </div>
          <span className="breakdown-plus">+</span>
          <div>
            <span>Extra runs</span>
            <strong>{extras}</strong>
          </div>
          <span className="breakdown-equals">=</span>
          <div className="breakdown-total">
            <span>Total runs</span>
            <strong>{totalRuns}</strong>
          </div>
        </div>

        <button
          className="login-btn scoring-submit"
          type="submit"
          disabled={
            loading ||
            extraRuns === '' ||
            (extraType !== 'NORMAL' && Number(extraRuns) < 1)
          }
        >
          {loading ? 'Recording...' : 'Record Delivery'}
        </button>

        {message && <p className="scoring-success" role="status">{message}</p>}
        {error && <p className="scoring-error" role="alert">{error}</p>}
      </form>
    </section>
  )
}

export default ScoringPanel
