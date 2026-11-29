
import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import axios from 'axios';
import './style.css';

const API = import.meta.env.VITE_API_URL || '';

const api = axios.create({
  baseURL: API
});

// Attach JWT token to API requests
api.interceptors.request.use(config => {
  const token = localStorage.getItem('qb_token');

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

// Restaurant card images
const restaurantPhotos = [
  'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=700',
  'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=700',
  'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=700',
  'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=700',
  'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=700',
  'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=700'
];

// Food categories
const foodCategories = [
  { name: 'Biryani', emoji: '🍛' },
  { name: 'Pizza', emoji: '🍕' },
  { name: 'Burgers', emoji: '🍔' },
  { name: 'South Indian', emoji: '🥘' },
  { name: 'Desserts', emoji: '🍰' },
  { name: 'Drinks', emoji: '🥤' }
];

function App() {
  const [mode, setMode] = useState('browse');

  const [token, setToken] = useState(
    localStorage.getItem('qb_token')
  );

  const [restaurants, setRestaurants] = useState([]);
  const [selected, setSelected] = useState(null);
  const [menu, setMenu] = useState([]);
  const [cart, setCart] = useState([]);
  const [msg, setMsg] = useState('');
  const [search, setSearch] = useState('');

  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    role: 'CUSTOMER'
  });

  // Load restaurants
  const load = async () => {
    try {
      const response = await api.get('/api/restaurants');

      setRestaurants(
        Array.isArray(response.data)
          ? response.data
          : []
      );

      setMsg('');

    } catch (error) {
      console.error('Restaurant loading error:', error);

      setMsg('Unable to load restaurants. Check backend services.');
    }
  };

  useEffect(() => {
    load();
  }, []);

  // Login and registration
  const auth = async () => {
    try {
      const response = await api.post(
        `/api/auth/${mode === 'login' ? 'login' : 'register'}`,
        form
      );

      const receivedToken = response.data.token;

      if (!receivedToken) {
        throw new Error('Authentication token not received');
      }

      localStorage.setItem('qb_token', receivedToken);

      setToken(receivedToken);

      setMsg('Logged in successfully');

      setMode('browse');

    } catch (error) {
      console.error('Authentication error:', error);

      setMsg(
        error.response?.data?.message ||
        error.response?.data?.error ||
        error.message ||
        'Authentication failed'
      );
    }
  };

  // Open restaurant menu
  const open = async (restaurant) => {
    setSelected(restaurant);
    setMenu([]);
    setMsg('');

    try {
      const response = await api.get(
        `/api/restaurants/${restaurant.restaurantId}/menu`
      );

      setMenu(
        Array.isArray(response.data)
          ? response.data
          : []
      );

    } catch (error) {
      console.error('Menu loading error:', error);

      setMsg('Menu unavailable');
    }
  };

  // Close selected restaurant
  const closeMenu = () => {
    setSelected(null);
    setMenu([]);
  };

  // Add item to cart
  const add = (item) => {
    setCart(previous => [...previous, item]);

    setMsg(`${item.name} added to cart`);
  };

  // Place order
  const checkout = async () => {
    if (!token) {
      setMode('login');
      setMsg('Login before ordering');
      return;
    }

    if (!selected || !cart.length) {
      setMsg('Please select a restaurant and add items.');
      return;
    }

    try {
      const items = cart.map(item => ({
        menuItemId: item.menuItemId,
        name: item.name,
        unitPrice: item.price,
        quantity: 1
      }));

      const response = await api.post('/api/orders', {
        restaurantId: selected.restaurantId,
        items
      });

      const orderId =
        response.data.id ?? response.data.orderId;

      setMsg(
        `Order placed successfully! Order #${orderId}. Payment status: ${response.data.status}`
      );

      setCart([]);

    } catch (error) {
      console.error(
        'Order error:',
        error.response?.data || error
      );

      setMsg(
        error.response?.data?.message ||
        error.response?.data?.error ||
        'Order failed. Please check the Order Service.'
      );
    }
  };

  // Search restaurants
  const filteredRestaurants = restaurants.filter(restaurant =>
    `${restaurant.name} ${restaurant.location}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  return (
    <div>

      {/* Navigation */}
      <header>
        <div
          className="brand"
          onClick={() => {
            setMode('browse');
            closeMenu();
          }}
          style={{ cursor: 'pointer' }}
        >
          QuickBite
        </div>

        <nav>
          <button onClick={() => setMode('browse')}>
            Browse
          </button>

          <button
            onClick={() => setMode(token ? 'account' : 'login')}
          >
            {token ? 'Account' : 'Login'}
          </button>

          <button onClick={() => setMode('restaurant')}>
            Restaurant Console
          </button>

          <span className="cart">
            Cart {cart.length}
          </span>
        </nav>
      </header>

      <main>

        {/* Notification */}
        {msg && (
          <div className="msg">
            {msg}
          </div>
        )}

        {/* Homepage */}
        {mode === 'browse' && (
          <>

            <section className="hero">
              <div>
                <p className="eyebrow">
                  DEMAND-DRIVEN DELIVERY
                </p>

                <h1>
                  Good food. Smarter orchestration.
                </h1>

                <p>
                  Discover amazing restaurants and get your
                  favourite food delivered through QuickBite.
                </p>
              </div>
            </section>

            {/* Search */}
            <section className="search-section">

              <p className="section-label">
                WHAT ARE YOU CRAVING TODAY?
              </p>

              <div className="search-box">
                <span>⌕</span>

                <input
                  type="text"
                  placeholder="Search restaurants or locations..."
                  value={search}
                  onChange={event => setSearch(event.target.value)}
                />
              </div>

            </section>

            {/* Categories */}
            <section className="category-section">

              <h2>Explore categories</h2>

              <div className="category-grid">

                {foodCategories.map(category => (
                  <div
                    className="category-card"
                    key={category.name}
                  >
                    <span>{category.emoji}</span>
                    <b>{category.name}</b>
                  </div>
                ))}

              </div>

            </section>

            {/* Restaurants */}
            <section className="restaurant-section">

              <div className="section-heading">

                <div>
                  <p className="section-label">
                    DISCOVER GREAT FOOD
                  </p>

                  <h2>Popular restaurants</h2>
                </div>

                <span className="restaurant-count">
                  {filteredRestaurants.length} restaurants
                </span>

              </div>

              <div className="grid">

                {filteredRestaurants.map((restaurant, index) => (
                  <article
                    className="card"
                    key={restaurant.restaurantId}
                  >

                    <div
                      className="restaurant-photo"
                      style={{
                        backgroundImage: `url("${restaurantPhotos[index % restaurantPhotos.length]}")`
                      }}
                    >
                      <span className="photo-tag">
                        QUICKBITE PICK
                      </span>
                    </div>

                    <div className="restaurant-info">

                      <h3>{restaurant.name}</h3>

                      <p>
                        📍 {restaurant.location}
                      </p>

                      <span className="pill">
                        Demand {restaurant.demandScore ?? 'Available'}
                      </span>

                      <button
                        onClick={() => open(restaurant)}
                      >
                        View menu →
                      </button>

                    </div>

                  </article>
                ))}

                {filteredRestaurants.length === 0 && (
                  <p className="empty-results">
                    {restaurants.length === 0
                      ? 'No restaurants available yet. Start your backend services and add restaurants.'
                      : 'No matching restaurants found. Try another search.'}
                  </p>
                )}

              </div>

            </section>

          </>
        )}

        {/* Selected restaurant menu */}
        {selected && mode === 'browse' && (
          <section className="panel">

            <div className="panelhead">

              <div>
                <h2>{selected.name}</h2>
                <p>{selected.location}</p>
              </div>

              <button onClick={closeMenu}>
                Close
              </button>

            </div>

            <div className="menu">

              {menu.map(item => (
                <div
                  className="menuitem"
                  key={item.menuItemId}
                >

                  <div>
                    <h3>{item.name}</h3>
                    <p>{item.description}</p>
                    <b>₹{item.price}</b>
                  </div>

                  <button
                    disabled={!item.available}
                    onClick={() => add(item)}
                  >
                    {item.available ? 'Add' : 'Unavailable'}
                  </button>

                </div>
              ))}

              {menu.length === 0 && (
                <p>No menu items available.</p>
              )}

            </div>

            <button
              className="primary"
              onClick={checkout}
            >
              Place order ({cart.length})
            </button>

          </section>
        )}

        {/* Login and registration */}
        {['login', 'register'].includes(mode) && (
          <section className="auth">

            <h2>
              {mode === 'login'
                ? 'Welcome back'
                : 'Create your QuickBite account'}
            </h2>

            {mode === 'register' && (
              <input
                placeholder="Name"
                value={form.name}
                onChange={event =>
                  setForm({ ...form, name: event.target.value })
                }
              />
            )}

            <input
              placeholder="Email"
              value={form.email}
              onChange={event =>
                setForm({ ...form, email: event.target.value })
              }
            />

            <input
              type="password"
              placeholder="Password"
              value={form.password}
              onChange={event =>
                setForm({ ...form, password: event.target.value })
              }
            />

            {mode === 'register' && (
              <select
                value={form.role}
                onChange={event =>
                  setForm({ ...form, role: event.target.value })
                }
              >
                <option value="CUSTOMER">CUSTOMER</option>
                <option value="RESTAURANT">RESTAURANT</option>
              </select>
            )}

            <button
              className="primary"
              onClick={auth}
            >
              {mode === 'login' ? 'Login' : 'Register'}
            </button>

            <button
              onClick={() =>
                setMode(mode === 'login' ? 'register' : 'login')
              }
            >
              {mode === 'login'
                ? 'Create account'
                : 'Already have an account?'}
            </button>

          </section>
        )}

        {/* Account */}
        {mode === 'account' && (
          <section className="panel">

            <h2>Account</h2>

            <p>
              Your JWT is stored locally for this demo.
            </p>

            <button
              onClick={() => {
                localStorage.removeItem('qb_token');
                setToken(null);
                setMode('browse');
                setMsg('Logged out successfully');
              }}
            >
              Logout
            </button>

          </section>
        )}

        {/* Restaurant Console */}
        {mode === 'restaurant' && (
          <RestaurantConsole
            token={token}
            msg={setMsg}
            reload={load}
          />
        )}

      </main>

    </div>
  );
}


// Restaurant Console
function RestaurantConsole({ token, msg, reload }) {

  const [restaurant, setRestaurant] = useState({
    name: '',
    location: ''
  });

  const [menuItem, setMenuItem] = useState({
    restaurantId: '',
    name: '',
    description: '',
    price: '',
    prepMinutes: 15
  });

  // Create restaurant
  const create = async () => {

    if (!restaurant.name.trim() || !restaurant.location.trim()) {
      msg('Please enter restaurant name and location');
      return;
    }

    try {

      const response = await api.post('/api/restaurants', {
        name: restaurant.name.trim(),
        location: restaurant.location.trim(),
        active: true
      });

      setMenuItem(previous => ({
        ...previous,
        restaurantId: response.data.restaurantId
      }));

      setRestaurant({
        name: '',
        location: ''
      });

      msg('Restaurant created successfully!');

      reload();

    } catch (error) {

      console.error(
        'Create restaurant error:',
        error.response?.data || error
      );

      msg(
        error.response?.data?.message ||
        error.response?.data?.error ||
        'Create restaurant failed'
      );
    }
  };

  // Add menu item
  const addMenuItem = async () => {

    if (
      !menuItem.restaurantId ||
      !menuItem.name.trim() ||
      !menuItem.price
    ) {
      msg('Please enter restaurant ID, item name and price');
      return;
    }

    try {

      await api.post(
        `/api/restaurants/${menuItem.restaurantId}/menu`,
        {
          name: menuItem.name.trim(),
          description: menuItem.description,
          price: Number(menuItem.price),
          prepMinutes: Number(menuItem.prepMinutes)
        }
      );

      msg('Menu item added successfully!');

      setMenuItem(previous => ({
        ...previous,
        name: '',
        description: '',
        price: ''
      }));

    } catch (error) {

      console.error(
        'Add menu item error:',
        error.response?.data || error
      );

      msg(
        error.response?.data?.message ||
        error.response?.data?.error ||
        'Menu add failed'
      );
    }
  };

  // Require login
  if (!token) {
    return (
      <section className="auth">

        <h2>Restaurant Console</h2>

        <p>Login as a RESTAURANT user first.</p>

        <button
          className="primary"
          onClick={() => msg('Please log in first using the Login button.')}
        >
          Please login to continue
        </button>

      </section>
    );
  }

  return (
    <section className="two">

      {/* Create restaurant */}
      <div className="auth">

        <h2>Create restaurant</h2>

        <input
          placeholder="Restaurant name"
          value={restaurant.name}
          onChange={event =>
            setRestaurant({
              ...restaurant,
              name: event.target.value
            })
          }
        />

        <input
          placeholder="Location"
          value={restaurant.location}
          onChange={event =>
            setRestaurant({
              ...restaurant,
              location: event.target.value
            })
          }
        />

        <button
          className="primary"
          onClick={create}
        >
          Create Restaurant
        </button>

      </div>

      {/* Add menu item */}
      <div className="auth">

        <h2>Add menu item</h2>

        <input
          placeholder="Restaurant ID"
          value={menuItem.restaurantId}
          onChange={event =>
            setMenuItem({
              ...menuItem,
              restaurantId: event.target.value
            })
          }
        />

        <input
          placeholder="Item name"
          value={menuItem.name}
          onChange={event =>
            setMenuItem({
              ...menuItem,
              name: event.target.value
            })
          }
        />

        <input
          placeholder="Description"
          value={menuItem.description}
          onChange={event =>
            setMenuItem({
              ...menuItem,
              description: event.target.value
            })
          }
        />

        <input
          type="number"
          placeholder="Price"
          value={menuItem.price}
          onChange={event =>
            setMenuItem({
              ...menuItem,
              price: event.target.value
            })
          }
        />

        <input
          type="number"
          placeholder="Prep minutes"
          value={menuItem.prepMinutes}
          onChange={event =>
            setMenuItem({
              ...menuItem,
              prepMinutes: event.target.value
            })
          }
        />

        <button
          className="primary"
          onClick={addMenuItem}
        >
          Add Menu Item
        </button>

      </div>

    </section>
  );
}

createRoot(
  document.getElementById('root')
).render(<App />);
