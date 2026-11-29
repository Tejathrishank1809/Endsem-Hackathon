
import { useEffect, useState } from 'react'
import './App.css'

const API = '/api'

function App() {
  const [token, setToken] = useState(
    () => sessionStorage.getItem('primehaven_token') || ''
  )
  const [role, setRole] = useState(
    () => sessionStorage.getItem('primehaven_role') || ''
  )
  const [username, setUsername] = useState(
    () => sessionStorage.getItem('primehaven_username') || ''
  )

  const [loginForm, setLoginForm] = useState({
    username: 'client',
    password: 'client123',
  })

  const [properties, setProperties] = useState([])
  const [selectedProperty, setSelectedProperty] = useState(null)

  const [paymentForm, setPaymentForm] = useState({
    customerName: '',
    customerEmail: '',
    paymentMethod: 'UPI',
    simulateOutcome: 'SUCCESS',
  })

  const [paymentResult, setPaymentResult] = useState(null)
  const [loginError, setLoginError] = useState('')
  const [appError, setAppError] = useState('')
  const [loading, setLoading] = useState(false)
  const [paymentLoading, setPaymentLoading] = useState(false)

  async function request(url, options = {}) {
    const response = await fetch(`${API}${url}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers,
      },
    })

    const text = await response.text()
    let data = {}

    try {
      data = text ? JSON.parse(text) : {}
    } catch {
      data = { message: text }
    }

    if (!response.ok) {
      throw new Error(
        data.message || data.error || `Request failed (${response.status})`
      )
    }

    return data
  }

  async function login(event) {
    event.preventDefault()
    setLoginError('')
    setLoading(true)

    try {
      const response = await fetch(`${API}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(loginForm),
      })

      const data = await response.json()

      if (!response.ok) {
        throw new Error(data.error || 'Invalid login credentials')
      }

      sessionStorage.setItem('primehaven_token', data.accessToken)
      sessionStorage.setItem('primehaven_role', data.role)
      sessionStorage.setItem('primehaven_username', loginForm.username)

      setToken(data.accessToken)
      setRole(data.role)
      setUsername(loginForm.username)
    } catch (error) {
      setLoginError(error.message)
    } finally {
      setLoading(false)
    }
  }

  function logout() {
    sessionStorage.removeItem('primehaven_token')
    sessionStorage.removeItem('primehaven_role')
    sessionStorage.removeItem('primehaven_username')

    setToken('')
    setRole('')
    setUsername('')
    setProperties([])
    setSelectedProperty(null)
    setPaymentResult(null)
    setAppError('')
  }

  async function loadProperties() {
    setLoading(true)
    setAppError('')

    try {
      const data = await request('/properties?status=AVAILABLE')
      setProperties(Array.isArray(data) ? data : [])
    } catch (error) {
      setAppError(error.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (token) {
      loadProperties()
    }
  }, [token])

  async function makePayment(event) {
    event.preventDefault()

    if (!selectedProperty) {
      setAppError('Please select a property first.')
      return
    }

    setPaymentLoading(true)
    setAppError('')
    setPaymentResult(null)

    try {
      const result = await request('/payments', {
        method: 'POST',
        body: JSON.stringify({
          propertyId: selectedProperty.id,
          customerName: paymentForm.customerName,
          customerEmail: paymentForm.customerEmail,
          paymentMethod: paymentForm.paymentMethod,
          simulateOutcome: paymentForm.simulateOutcome,
        }),
      })

      setPaymentResult(result)
    } catch (error) {
      setAppError(error.message)
    } finally {
      setPaymentLoading(false)
    }
  }

  function formatPrice(price) {
    if (price === null || price === undefined) return 'Price unavailable'

    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(Number(price))
  }

  if (!token) {
    return (
      <div className="app-shell">
        <header className="navbar">
          <div className="brand">
            <span className="brand-icon">P</span>
            <span>PrimeHaven</span>
          </div>
          <span className="nav-caption">Real Estate Platform</span>
        </header>

        <main className="login-layout">
          <section className="welcome-panel">
            <p className="eyebrow">FIND YOUR PLACE</p>
            <h1>Discover a place you'll love to call home.</h1>
            <p>
              Explore properties, find your ideal home, and experience a
              simple property payment demonstration with PrimeHaven.
            </p>
            <div className="welcome-stats">
              <div>
                <strong>Explore</strong>
                <span>Available properties</span>
              </div>
              <div>
                <strong>Connect</strong>
                <span>Simple user access</span>
              </div>
              <div>
                <strong>Experience</strong>
                <span>Demo payments</span>
              </div>
            </div>
          </section>

          <section className="login-card">
            <p className="eyebrow">WELCOME BACK</p>
            <h2>Sign in to PrimeHaven</h2>
            <p className="muted">
              Enter your account details to continue.
            </p>

            <form onSubmit={login}>
              <label>Username</label>
              <input
                value={loginForm.username}
                onChange={(event) =>
                  setLoginForm({
                    ...loginForm,
                    username: event.target.value,
                  })
                }
                required
                placeholder="Enter username"
              />

              <label>Password</label>
              <input
                type="password"
                value={loginForm.password}
                onChange={(event) =>
                  setLoginForm({
                    ...loginForm,
                    password: event.target.value,
                  })
                }
                required
                placeholder="Enter password"
              />

              {loginError && <div className="error-message">{loginError}</div>}

              <button className="primary-button" disabled={loading}>
                {loading ? 'Signing in...' : 'Sign In'}
              </button>
            </form>

            <div className="demo-credentials">
              <strong>Demo accounts</strong>
              <p>Client: client / client123</p>
              <p>Agent: agent / agent123</p>
            </div>
          </section>
        </main>

        <footer className="footer">
          © 2026 PrimeHaven Real Estate Platform
        </footer>
      </div>
    )
  }

  return (
    <div className="app-shell">
      <header className="navbar">
        <div className="brand">
          <span className="brand-icon">P</span>
          <span>PrimeHaven</span>
        </div>

        <div className="nav-user">
          <span>
            {username} <small>({role})</small>
          </span>
          <button className="outline-button" onClick={logout}>
            Logout
          </button>
        </div>
      </header>

      <main className="dashboard">
        <section className="dashboard-heading">
          <div>
            <p className="eyebrow">PROPERTY DISCOVERY</p>
            <h1>Find your perfect property</h1>
            <p className="muted">
              Explore the properties currently available on PrimeHaven.
            </p>
          </div>
          <button className="outline-button" onClick={loadProperties}>
            Refresh Properties
          </button>
        </section>

        {appError && <div className="error-message">{appError}</div>}

        {loading && <p className="loading-text">Loading properties...</p>}

        {!loading && properties.length === 0 && !appError && (
          <div className="empty-state">
            <h3>No available properties found</h3>
            <p>Please check again after properties have been added.</p>
          </div>
        )}

        <section className="property-grid">
          {properties.map((property) => (
            <article className="property-card" key={property.id}>
              <div className="property-image">
                <span>PRIMEHAVEN PROPERTY</span>
              </div>

              <div className="property-content">
                <span className="property-status">
                  {property.status || 'AVAILABLE'}
                </span>
                <h3>{property.title || `Property ${property.id}`}</h3>
                <p className="muted">
                  {property.city || property.address || 'Location not specified'}
                </p>
                <h2 className="price">{formatPrice(property.price)}</h2>

                <button
                  className="primary-button"
                  onClick={() => {
                    setSelectedProperty(property)
                    setPaymentResult(null)
                    setAppError('')
                  }}
                >
                  Select Property
                </button>
              </div>
            </article>
          ))}
        </section>

        {selectedProperty && (
          <section className="payment-section">
            <div className="section-heading">
              <p className="eyebrow">DEMO CHECKOUT</p>
              <h2>Complete your payment demonstration</h2>
              <p className="muted">
                Selected property: {selectedProperty.title || selectedProperty.id}
              </p>
              <h2 className="price">
                {formatPrice(selectedProperty.price)}
              </h2>
            </div>

            {!paymentResult ? (
              <form className="payment-form" onSubmit={makePayment}>
                <label>Customer Name</label>
                <input
                  value={paymentForm.customerName}
                  onChange={(event) =>
                    setPaymentForm({
                      ...paymentForm,
                      customerName: event.target.value,
                    })
                  }
                  required
                  placeholder="Enter your name"
                />

                <label>Email Address</label>
                <input
                  type="email"
                  value={paymentForm.customerEmail}
                  onChange={(event) =>
                    setPaymentForm({
                      ...paymentForm,
                      customerEmail: event.target.value,
                    })
                  }
                  required
                  placeholder="Enter your email"
                />

                <label>Payment Method</label>
                <select
                  value={paymentForm.paymentMethod}
                  onChange={(event) =>
                    setPaymentForm({
                      ...paymentForm,
                      paymentMethod: event.target.value,
                    })
                  }
                >
                  <option value="UPI">UPI</option>
                  <option value="CARD">Card</option>
                  <option value="NET_BANKING">Net Banking</option>
                </select>

                <label>Simulate Payment Result</label>
                <select
                  value={paymentForm.simulateOutcome}
                  onChange={(event) =>
                    setPaymentForm({
                      ...paymentForm,
                      simulateOutcome: event.target.value,
                    })
                  }
                >
                  <option value="SUCCESS">SUCCESS</option>
                  <option value="FAILED">FAILED</option>
                  <option value="PENDING">PENDING</option>
                </select>

                <p className="demo-notice">
                  This is a demonstration only. No real money is transferred.
                  Do not enter real card or banking details.
                </p>

                <button className="primary-button" disabled={paymentLoading}>
                  {paymentLoading ? 'Processing...' : 'Simulate Payment'}
                </button>
              </form>
            ) : (
              <div className="payment-result">
                <h3>Payment response received</h3>
                <p>
                  Status: <strong>{paymentResult.status}</strong>
                </p>
                <p>
                  Transaction: {paymentResult.transactionReference}
                </p>
                <p>Payment ID: {paymentResult.id}</p>
                <p>Amount: {formatPrice(paymentResult.amount)}</p>
                <p>Method: {paymentResult.paymentMethod}</p>

                <button
                  className="primary-button"
                  onClick={() => {
                    setPaymentResult(null)
                    setSelectedProperty(null)
                  }}
                >
                  Back to Properties
                </button>
              </div>
            )}
          </section>
        )}
      </main>

      <footer className="footer">
        © 2026 PrimeHaven Real Estate Platform · Demo payment environment
      </footer>
    </div>
  )
}

export default App

