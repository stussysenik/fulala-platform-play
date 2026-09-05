// ============================================================================
// SQLite schema — faithful port of the Nuxt server/utils/db.ts SCHEMA.
// Single source of truth for the table structure.
// ============================================================================
package fulala.server

object SchemaDb:
  val Schema: String =
    """
CREATE TABLE IF NOT EXISTS stores (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, slug TEXT NOT NULL UNIQUE,
  address TEXT, phone TEXT, timezone TEXT NOT NULL DEFAULT 'Europe/Prague',
  currency TEXT NOT NULL DEFAULT 'CZK', isActive INTEGER NOT NULL DEFAULT 1,
  settings TEXT NOT NULL DEFAULT '{}', createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS members (
  id TEXT PRIMARY KEY, cardUid TEXT NOT NULL UNIQUE, storeId TEXT REFERENCES stores(id),
  name TEXT, email TEXT, phone TEXT, avatarEmoji TEXT DEFAULT '🥟',
  points INTEGER NOT NULL DEFAULT 0, lifetimePoints INTEGER NOT NULL DEFAULT 0,
  tier TEXT NOT NULL DEFAULT 'dough', visits INTEGER NOT NULL DEFAULT 0,
  streak INTEGER NOT NULL DEFAULT 0, lastVisit INTEGER,
  achievements TEXT NOT NULL DEFAULT '[]', preferences TEXT NOT NULL DEFAULT '{}',
  paymentMethodId TEXT, nfcToken TEXT, isActive INTEGER NOT NULL DEFAULT 1,
  createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_members_card ON members(cardUid);
CREATE INDEX IF NOT EXISTS idx_members_store ON members(storeId);

CREATE TABLE IF NOT EXISTS member_transactions (
  id TEXT PRIMARY KEY, memberId TEXT NOT NULL REFERENCES members(id),
  storeId TEXT REFERENCES stores(id), type TEXT NOT NULL,
  pointsDelta INTEGER NOT NULL DEFAULT 0, amount INTEGER, orderId TEXT,
  description TEXT, actor TEXT NOT NULL, at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_tx_member ON member_transactions(memberId);
CREATE INDEX IF NOT EXISTS idx_tx_at ON member_transactions(at);

CREATE TABLE IF NOT EXISTS achievements (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT,
  icon TEXT NOT NULL, category TEXT NOT NULL DEFAULT 'ordering',
  threshold INTEGER NOT NULL, metric TEXT NOT NULL,
  pointsReward INTEGER NOT NULL DEFAULT 0, isActive INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS categories (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, displayName TEXT NOT NULL,
  displayNameLocal TEXT, subtitle TEXT, sortOrder INTEGER NOT NULL DEFAULT 0,
  isActive INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS menu_items (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT, price INTEGER NOT NULL,
  categoryId TEXT NOT NULL REFERENCES categories(id), isAvailable INTEGER NOT NULL DEFAULT 1,
  archivedAt INTEGER, sortOrder INTEGER NOT NULL DEFAULT 0, imageUrl TEXT,
  allergens TEXT, nameLocal TEXT, nameChinese TEXT, nameGerman TEXT, signatureEmoji TEXT,
  quantity TEXT, isSweet INTEGER, isFeatured INTEGER, isGlutenFree INTEGER,
  portionGrams INTEGER, servingSize TEXT, priceTiers TEXT, itemCode TEXT,
  optionGroups TEXT, dietaryTags TEXT, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_menu_category ON menu_items(categoryId);
CREATE INDEX IF NOT EXISTS idx_menu_available ON menu_items(isAvailable, archivedAt);

CREATE TABLE IF NOT EXISTS orders (
  id TEXT PRIMARY KEY, orderType TEXT NOT NULL, fulfilment TEXT, status TEXT NOT NULL DEFAULT 'pending',
  channel TEXT NOT NULL DEFAULT 'main', tableToken TEXT, tableSessionId TEXT REFERENCES table_sessions(id),
  dayKey TEXT, dailyNumber INTEGER,
  customerName TEXT, customerPhone TEXT, deliveryAddress TEXT,
  fulfilAt INTEGER, subtotal INTEGER NOT NULL DEFAULT 0, tax INTEGER NOT NULL DEFAULT 0,
  total INTEGER NOT NULL DEFAULT 0, note TEXT, createdBy TEXT NOT NULL, createdAt INTEGER NOT NULL, dueAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_due ON orders(dueAt);
CREATE INDEX IF NOT EXISTS idx_orders_day ON orders(dayKey, dailyNumber);
CREATE INDEX IF NOT EXISTS idx_orders_type_due ON orders(orderType, dueAt);

CREATE TABLE IF NOT EXISTS order_lines (
  id TEXT PRIMARY KEY, orderId TEXT NOT NULL REFERENCES orders(id), menuItemId TEXT NOT NULL,
  name TEXT NOT NULL, unitPrice INTEGER NOT NULL, quantity INTEGER NOT NULL,
  options TEXT NOT NULL DEFAULT '[]', note TEXT, sortOrder INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS payments (
  id TEXT PRIMARY KEY, orderId TEXT NOT NULL REFERENCES orders(id), tender TEXT NOT NULL,
  amount INTEGER NOT NULL, status TEXT NOT NULL DEFAULT 'pending', externalRef TEXT, createdAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS order_ledger (
  id TEXT PRIMARY KEY, orderId TEXT NOT NULL REFERENCES orders(id), type TEXT NOT NULL,
  status TEXT, tender TEXT, amount INTEGER, note TEXT, actor TEXT NOT NULL,
  at INTEGER NOT NULL, prevHash TEXT NOT NULL, hash TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_ledger_order ON order_ledger(orderId);

CREATE TABLE IF NOT EXISTS game_profiles (
  id TEXT PRIMARY KEY, kind TEXT NOT NULL, xp INTEGER NOT NULL DEFAULT 0,
  level INTEGER NOT NULL DEFAULT 1, streak INTEGER NOT NULL DEFAULT 0,
  ordersPlaced INTEGER NOT NULL DEFAULT 0, achievements TEXT NOT NULL DEFAULT '[]',
  createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
  id TEXT PRIMARY KEY, email TEXT NOT NULL UNIQUE, name TEXT NOT NULL,
  passwordHash TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'waiter',
  isActive INTEGER NOT NULL DEFAULT 1, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role, isActive);

CREATE TABLE IF NOT EXISTS sessions (
  id TEXT PRIMARY KEY, userId TEXT NOT NULL REFERENCES users(id),
  token TEXT NOT NULL UNIQUE, expiresAt INTEGER NOT NULL, createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_sessions_token ON sessions(token);
CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(userId);
CREATE INDEX IF NOT EXISTS idx_sessions_expires ON sessions(expiresAt);

CREATE TABLE IF NOT EXISTS login_attempts (
  id TEXT PRIMARY KEY, email TEXT, ip TEXT, success INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_login_email ON login_attempts(email, createdAt);

CREATE TABLE IF NOT EXISTS floor_plans (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, level TEXT,
  sortOrder INTEGER NOT NULL DEFAULT 0, isActive INTEGER NOT NULL DEFAULT 1, createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_floor_active ON floor_plans(isActive);

CREATE TABLE IF NOT EXISTS dining_tables (
  id TEXT PRIMARY KEY, floorId TEXT REFERENCES floor_plans(id),
  label TEXT NOT NULL, seats INTEGER NOT NULL DEFAULT 2, status TEXT NOT NULL DEFAULT 'free',
  posX REAL, posY REAL, sortOrder INTEGER NOT NULL DEFAULT 0, isActive INTEGER NOT NULL DEFAULT 1, createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_tables_floor ON dining_tables(floorId, label);
CREATE INDEX IF NOT EXISTS idx_tables_status ON dining_tables(status);
CREATE INDEX IF NOT EXISTS idx_tables_active ON dining_tables(isActive);

CREATE TABLE IF NOT EXISTS qr_codes (
  id TEXT PRIMARY KEY, tableId TEXT REFERENCES dining_tables(id),
  token TEXT NOT NULL UNIQUE, url TEXT, isActive INTEGER NOT NULL DEFAULT 1,
  createdAt INTEGER NOT NULL, rotatedAt INTEGER
);
CREATE INDEX IF NOT EXISTS idx_qr_token ON qr_codes(token);
CREATE INDEX IF NOT EXISTS idx_qr_table ON qr_codes(tableId, isActive);

CREATE TABLE IF NOT EXISTS table_sessions (
  id TEXT PRIMARY KEY, tableId TEXT REFERENCES dining_tables(id),
  token TEXT NOT NULL UNIQUE, status TEXT NOT NULL DEFAULT 'open',
  dayKey TEXT, openedAt INTEGER NOT NULL, closedAt INTEGER
);
CREATE INDEX IF NOT EXISTS idx_tbsession_table ON table_sessions(tableId, status);
CREATE INDEX IF NOT EXISTS idx_tbsession_day ON table_sessions(dayKey);

CREATE TABLE IF NOT EXISTS order_counters (
  id TEXT PRIMARY KEY, dayKey TEXT NOT NULL, channel TEXT NOT NULL DEFAULT 'main',
  counter INTEGER NOT NULL DEFAULT 0, UNIQUE(dayKey, channel)
);
CREATE INDEX IF NOT EXISTS idx_counter_day_channel ON order_counters(dayKey, channel);

CREATE TABLE IF NOT EXISTS print_jobs (
  id TEXT PRIMARY KEY, orderId TEXT REFERENCES orders(id),
  jobType TEXT NOT NULL DEFAULT 'receipt', status TEXT NOT NULL DEFAULT 'pending',
  payload TEXT, attempts INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL, completedAt INTEGER
);
CREATE INDEX IF NOT EXISTS idx_print_status ON print_jobs(status, createdAt);
CREATE INDEX IF NOT EXISTS idx_print_order ON print_jobs(orderId);

CREATE TABLE IF NOT EXISTS ledger_head (
  orderId TEXT PRIMARY KEY REFERENCES orders(id), hash TEXT NOT NULL, updatedAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
  id TEXT PRIMARY KEY, reservationType TEXT NOT NULL DEFAULT 'table',
  guestName TEXT NOT NULL, phone TEXT NOT NULL, email TEXT,
  partySize INTEGER NOT NULL DEFAULT 2, date TEXT NOT NULL, timeSlot TEXT NOT NULL,
  endTime TEXT, eventType TEXT, specialRequests TEXT,
  status TEXT NOT NULL DEFAULT 'pending', tableId TEXT,
  createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_res_date ON reservations(date, status);
CREATE INDEX IF NOT EXISTS idx_res_phone ON reservations(phone);

CREATE TABLE IF NOT EXISTS gallery_images (
  id TEXT PRIMARY KEY, title TEXT, category TEXT NOT NULL DEFAULT 'food',
  url TEXT NOT NULL, sortOrder INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_gallery_cat ON gallery_images(category);

CREATE TABLE IF NOT EXISTS tv_screens (
  slug TEXT PRIMARY KEY, title TEXT NOT NULL, subtitle TEXT,
  defaultCategory TEXT, isTvScreen INTEGER NOT NULL DEFAULT 1,
  archived INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS display_sections (
  id TEXT PRIMARY KEY, slug TEXT NOT NULL, sortOrder INTEGER NOT NULL DEFAULT 0,
  config TEXT NOT NULL DEFAULT '{}'
);
CREATE INDEX IF NOT EXISTS idx_disp_sections_slug ON display_sections(slug, sortOrder);

CREATE TABLE IF NOT EXISTS canvas_docs (
  slug TEXT PRIMARY KEY, doc TEXT NOT NULL, published INTEGER NOT NULL DEFAULT 0,
  updatedAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS settings (
  key TEXT PRIMARY KEY, value TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS event_packages (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT,
  minGuests INTEGER NOT NULL DEFAULT 10, maxGuests INTEGER NOT NULL DEFAULT 50,
  pricePerPerson INTEGER NOT NULL DEFAULT 0, depositRequired INTEGER NOT NULL DEFAULT 0,
  includedItems TEXT NOT NULL DEFAULT '[]', isActive INTEGER NOT NULL DEFAULT 1,
  createdAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS catering_menus (
  id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT,
  minOrderAmount INTEGER NOT NULL DEFAULT 0, deliveryRadius INTEGER,
  items TEXT NOT NULL DEFAULT '[]', isActive INTEGER NOT NULL DEFAULT 1,
  createdAt INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS school_meals (
  id TEXT PRIMARY KEY, weekNumber INTEGER NOT NULL, year INTEGER NOT NULL,
  dayOfWeek TEXT NOT NULL, items TEXT NOT NULL DEFAULT '[]',
  pricePerMeal INTEGER NOT NULL DEFAULT 0, isActive INTEGER NOT NULL DEFAULT 1,
  createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_school_meals_week ON school_meals(year, weekNumber);

CREATE TABLE IF NOT EXISTS layouts (
  id TEXT PRIMARY KEY, pageType TEXT NOT NULL DEFAULT 'display',
  layoutType TEXT NOT NULL DEFAULT 'standard-list',
  config TEXT NOT NULL DEFAULT '{}', isActive INTEGER NOT NULL DEFAULT 0,
  createdAt INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_layouts_page_type ON layouts(pageType);
"""
