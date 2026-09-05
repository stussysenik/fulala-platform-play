// ============================================================================
// Repository layer — faithful port of the Nuxt server/utils/db.ts repos.
// Raw JDBC over the single SQLite connection. Each method mirrors its TS
// counterpart so the two codebases stay navigable 1:1.
//
// Conventions (matching the TS source):
//   - Booleans are stored as 0/1 INTEGER.
//   - Arrays/records are JSON-encoded TEXT (uPickle handles them on the wire).
//   - Timestamps are epoch-millis Long.
// ============================================================================
package fulala.server

import java.sql.{Connection, ResultSet}
import javax.inject.{Inject, Singleton}

@Singleton
class Repo @Inject()(db: Db):

  private def conn: Connection = db.conn

  // --- scalar helpers -------------------------------------------------------

  private def bool(v: Any): Boolean = v match
    case null => false
    case 0 => false
    case 1 => true
    case i: Int => i != 0
    case l: Long => l != 0
    case s: String => s == "1" || s.equalsIgnoreCase("true")
    case _ => false

  private def str(v: Any): String = if v == null then null else v.toString

  private def int(v: Any): Int = v match
    case null => 0
    case i: Int => i
    case l: Long => l.toInt
    case d: Double => d.toInt
    case s: String => s.toIntOption.getOrElse(0)
    case _ => 0

  private def long(v: Any): Long = v match
    case null => 0L
    case l: Long => l
    case i: Int => i.toLong
    case d: Double => d.toLong
    case s: String => s.toLongOption.getOrElse(0L)
    case _ => 0L

  private def optStr(r: ResultSet, c: String): Option[String] =
    val v = r.getString(c); if r.wasNull() then None else Option(v)

  private def optLong(r: ResultSet, c: String): Option[Long] =
    val v = r.getLong(c); if r.wasNull() then None else Some(v)

  private def optInt(r: ResultSet, c: String): Option[Int] =
    val v = r.getInt(c); if r.wasNull() then None else Some(v)

  private def optDouble(r: ResultSet, c: String): Option[Double] =
    val v = r.getDouble(c); if r.wasNull() then None else Some(v)

  private def optBool(r: ResultSet, c: String): Option[Boolean] =
    val v = r.getInt(c); if r.wasNull() then None else Some(v != 0)

  private def now(): Long = System.currentTimeMillis()

  // --- menu -----------------------------------------------------------------

  def listCategories(): List[fulala.shared.Category] =
    val st = conn.prepareStatement("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.Category]()
    while rs.next() do buf += fulala.shared.Category(
      id = rs.getString("id"), name = rs.getString("name"), displayName = rs.getString("displayName"),
      displayNameLocal = optStr(rs, "displayNameLocal"), subtitle = optStr(rs, "subtitle"),
      sortOrder = rs.getInt("sortOrder"), isActive = bool(rs.getInt("isActive")),
    )
    rs.close(); st.close()
    buf.toList

  def listMenuItems(activeOnly: Boolean = true): List[fulala.shared.MenuItem] =
    val where = if activeOnly then "WHERE isAvailable = 1 AND archivedAt IS NULL" else ""
    val st = conn.prepareStatement(s"SELECT * FROM menu_items $where ORDER BY categoryId, sortOrder")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.MenuItem]()
    while rs.next() do buf += rowToMenuItem(rs)
    rs.close(); st.close()
    buf.toList

  def getMenuItem(id: String): Option[fulala.shared.MenuItem] =
    val st = conn.prepareStatement("SELECT * FROM menu_items WHERE id = ?")
    st.setString(1, id)
    val rs = st.executeQuery()
    val item = if rs.next() then Some(rowToMenuItem(rs)) else None
    rs.close(); st.close()
    item

  def listMenuByCategory(includeUnavailable: Boolean = false): List[fulala.shared.DishCategory] =
    val categories = listCategories()
    val items = listMenuItems(!includeUnavailable)
    val byCat = items.groupBy(_.categoryId)
    categories.map(c => fulala.shared.DishCategory(c, byCat.getOrElse(c.id, Nil)))

  private def rowToMenuItem(rs: ResultSet): fulala.shared.MenuItem =
    fulala.shared.MenuItem(
      id = rs.getString("id"), name = rs.getString("name"), description = optStr(rs, "description"),
      price = rs.getInt("price"), categoryId = rs.getString("categoryId"),
      isAvailable = bool(rs.getInt("isAvailable")), archivedAt = optLong(rs, "archivedAt"),
      sortOrder = rs.getInt("sortOrder"), imageUrl = optStr(rs, "imageUrl"),
      allergens = readList(rs, "allergens"), nameLocal = optStr(rs, "nameLocal"),
      nameChinese = optStr(rs, "nameChinese"), nameGerman = optStr(rs, "nameGerman"),
      signatureEmoji = optStr(rs, "signatureEmoji"), quantity = optStr(rs, "quantity"),
      isSweet = bool(rs.getInt("isSweet")), isFeatured = bool(rs.getInt("isFeatured")),
      isGlutenFree = bool(rs.getInt("isGlutenFree")), dietaryTags = readList(rs, "dietaryTags"),
    )

  /** Read a JSON array column as a List[String]; null/blank -> Nil. */
  private def readList(rs: ResultSet, col: String): List[String] =
    optStr(rs, col).filter(_.nonEmpty) match
      case None => Nil
      case Some(raw) =>
        try upickle.default.read[List[String]](raw)
        catch case _ => Nil

  // --- orders ---------------------------------------------------------------

  def getOrder(id: String): Option[fulala.shared.Order] =
    val st = conn.prepareStatement("SELECT * FROM orders WHERE id = ?")
    st.setString(1, id)
    val rs = st.executeQuery()
    val order = if rs.next() then Some(rowToOrder(rs)) else None
    rs.close(); st.close()
    order.map(o => enrichOrder(o))

  private def enrichOrder(o: fulala.shared.Order): fulala.shared.Order =
    val lines =
      val st = conn.prepareStatement("SELECT * FROM order_lines WHERE orderId = ? ORDER BY sortOrder")
      st.setString(1, o.id)
      val rs = st.executeQuery()
      val buf = scala.collection.mutable.ListBuffer[fulala.shared.OrderLine]()
      while rs.next() do buf += fulala.shared.OrderLine(
        id = rs.getString("id"), menuItemId = rs.getString("menuItemId"), name = rs.getString("name"),
        unitPrice = rs.getInt("unitPrice"), quantity = rs.getInt("quantity"),
        options = readOptions(rs, "options"), note = optStr(rs, "note"),
      )
      rs.close(); st.close()
      buf.toList
    val payments =
      val st = conn.prepareStatement("SELECT * FROM payments WHERE orderId = ?")
      st.setString(1, o.id)
      val rs = st.executeQuery()
      val buf = scala.collection.mutable.ListBuffer[fulala.shared.Payment]()
      while rs.next() do buf += fulala.shared.Payment(
        id = rs.getString("id"), tender = rs.getString("tender"), amount = rs.getInt("amount"),
        status = rs.getString("status"), createdAt = rs.getLong("createdAt"), externalRef = optStr(rs, "externalRef"),
      )
      rs.close(); st.close()
      buf.toList
    o.copy(lines = lines, payments = payments)

  private def readOptions(rs: ResultSet, col: String): List[fulala.shared.OrderLineOption] =
    optStr(rs, col).filter(_.nonEmpty) match
      case None => Nil
      case Some(raw) => try upickle.default.read[List[fulala.shared.OrderLineOption]](raw) catch case _ => Nil

  private def rowToOrder(rs: ResultSet): fulala.shared.Order =
    fulala.shared.Order(
      id = rs.getString("id"), orderType = rs.getString("orderType"), fulfilment = optStr(rs, "fulfilment"),
      status = rs.getString("status"), channel = rs.getString("channel"), tableToken = optStr(rs, "tableToken"),
      customerName = optStr(rs, "customerName"), customerPhone = optStr(rs, "customerPhone"),
      deliveryAddress = optStr(rs, "deliveryAddress"), fulfilAt = optLong(rs, "fulfilAt"),
      subtotal = rs.getInt("subtotal"), tax = rs.getInt("tax"), total = rs.getInt("total"),
      note = optStr(rs, "note"), createdBy = rs.getString("createdBy"),
      createdAt = rs.getLong("createdAt"), dueAt = rs.getLong("dueAt"),
    )

  def listAllOrders(): List[fulala.shared.Order] =
    val st = conn.prepareStatement("SELECT * FROM orders ORDER BY createdAt DESC")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.Order]()
    while rs.next() do buf += enrichOrder(rowToOrder(rs))
    rs.close(); st.close()
    buf.toList

  def listOpenOrders(): List[fulala.shared.Order] =
    val st = conn.prepareStatement("SELECT * FROM orders WHERE status IN ('confirmed','preparing','ready') ORDER BY dueAt")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.Order]()
    while rs.next() do buf += enrichOrder(rowToOrder(rs))
    rs.close(); st.close()
    buf.toList

  def insertOrder(o: fulala.shared.Order): Unit =
    val st = conn.prepareStatement(
      """INSERT INTO orders (id, orderType, fulfilment, status, channel, tableToken, customerName,
         deliveryAddress, fulfilAt, subtotal, tax, total, note, createdBy, createdAt, dueAt)
         VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)""")
    st.setString(1, o.id); st.setString(2, o.orderType); setOptStr(st, 3, o.fulfilment)
    st.setString(4, o.status); st.setString(5, o.channel); setOptStr(st, 6, o.tableToken)
    setOptStr(st, 7, o.customerName); setOptStr(st, 8, o.deliveryAddress)
    setOptLong(st, 9, o.fulfilAt); st.setInt(10, o.subtotal); st.setInt(11, o.tax); st.setInt(12, o.total)
    setOptStr(st, 13, o.note); st.setString(14, o.createdBy); st.setLong(15, o.createdAt); st.setLong(16, o.dueAt)
    st.executeUpdate(); st.close()
    val ls = conn.prepareStatement(
      "INSERT INTO order_lines (id, orderId, menuItemId, name, unitPrice, quantity, options, note, sortOrder) VALUES (?,?,?,?,?,?,?,?,?)")
    o.lines.zipWithIndex.foreach { case (l, i) =>
      ls.setString(1, l.id); ls.setString(2, o.id); ls.setString(3, l.menuItemId); ls.setString(4, l.name)
      ls.setInt(5, l.unitPrice); ls.setInt(6, l.quantity)
      ls.setString(7, if l.options.isEmpty then "[]" else upickle.default.write(l.options))
      setOptStr(ls, 8, l.note); ls.setInt(9, i); ls.executeUpdate()
    }
    ls.close()

  def updateOrderStatus(id: String, status: String): Unit =
    val st = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")
    st.setString(1, status); st.setString(2, id); st.executeUpdate(); st.close()

  private def setOptStr(st: java.sql.PreparedStatement, i: Int, v: Option[String]): Unit =
    if v.isDefined then st.setString(i, v.get) else st.setNull(i, java.sql.Types.VARCHAR)
  private def setOptLong(st: java.sql.PreparedStatement, i: Int, v: Option[Long]): Unit =
    if v.isDefined then st.setLong(i, v.get) else st.setNull(i, java.sql.Types.BIGINT)

  // --- QR / table sessions --------------------------------------------------

  def getDiningTableByToken(token: String): Option[fulala.shared.DiningTable] =
    val st = conn.prepareStatement("SELECT t.* FROM dining_tables t JOIN qr_codes q ON q.tableId = t.id WHERE q.token = ? AND q.isActive = 1")
    st.setString(1, token)
    val rs = st.executeQuery()
    val t = if rs.next() then Some(rowToTable(rs)) else None
    rs.close(); st.close()
    t

  private def rowToTable(rs: ResultSet): fulala.shared.DiningTable =
    fulala.shared.DiningTable(
      id = rs.getString("id"), floorId = optStr(rs, "floorId"), label = rs.getString("label"),
      seats = rs.getInt("seats"), status = rs.getString("status"), posX = optDouble(rs, "posX"),
      posY = optDouble(rs, "posY"), sortOrder = rs.getInt("sortOrder"), isActive = bool(rs.getInt("isActive")),
    )

  def getDiningTableById(id: String): Option[fulala.shared.DiningTable] =
    val st = conn.prepareStatement("SELECT * FROM dining_tables WHERE id = ?")
    st.setString(1, id)
    val rs = st.executeQuery()
    val t = if rs.next() then Some(rowToTable(rs)) else None
    rs.close(); st.close()
    t

  def getOpenTableSession(tableId: String): Option[TableSession] =
    val st = conn.prepareStatement("SELECT * FROM table_sessions WHERE tableId = ? AND status = 'open' ORDER BY openedAt DESC LIMIT 1")
    st.setString(1, tableId)
    val rs = st.executeQuery()
    val s = if rs.next() then Some(rowToSession(rs)) else None
    rs.close(); st.close()
    s

  def openTableSession(tableId: String): TableSession =
    getOpenTableSession(tableId).getOrElse {
      val s = TableSession(id = newId(), tableId = Some(tableId), token = newToken(), status = "open", dayKey = Some(dayKeyNow()), openedAt = now(), closedAt = None)
      val st = conn.prepareStatement("INSERT INTO table_sessions (id, tableId, token, status, dayKey, openedAt) VALUES (?,?,?,?,?,?)")
      st.setString(1, s.id); setOptStr(st, 2, s.tableId); st.setString(3, s.token); st.setString(4, s.status)
      setOptStr(st, 5, s.dayKey); st.setLong(6, s.openedAt); st.executeUpdate(); st.close()
      s
    }

  private def rowToSession(rs: ResultSet): TableSession =
    TableSession(id = rs.getString("id"), tableId = optStr(rs, "tableId"), token = rs.getString("token"),
      status = rs.getString("status"), dayKey = optStr(rs, "dayKey"), openedAt = rs.getLong("openedAt"),
      closedAt = optLong(rs, "closedAt"))

  /** Resolve a QR session token to its table session. */
  def getTableSessionByToken(token: String): Option[TableSession] =
    val st = conn.prepareStatement("SELECT * FROM table_sessions WHERE token = ? AND status = 'open'")
    st.setString(1, token)
    val rs = st.executeQuery()
    val s = if rs.next() then Some(rowToSession(rs)) else None
    rs.close(); st.close()
    s

  /** Look up a raw QR token: None = never existed, Some(isActive) = exists. */
  def lookupQrToken(token: String): Option[Boolean] =
    val st = conn.prepareStatement("SELECT isActive FROM qr_codes WHERE token = ?")
    st.setString(1, token)
    val rs = st.executeQuery()
    val v = if rs.next() then Some(bool(rs.getInt("isActive"))) else None
    rs.close(); st.close()
    v

  /** Active tables joined with their active QR token (staff-facing list). */
  def listActiveQrTableTokens(): List[ActiveTableToken] =
    val st = conn.prepareStatement(
      """SELECT t.id, t.label, t.seats, q.token FROM dining_tables t
         LEFT JOIN qr_codes q ON q.tableId = t.id AND q.isActive = 1
         WHERE t.isActive = 1 GROUP BY t.id ORDER BY t.sortOrder""")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[ActiveTableToken]()
    while rs.next() do buf += ActiveTableToken(
      rs.getString("id"), rs.getString("label"), rs.getInt("seats"), optStr(rs, "token"))
    rs.close(); st.close()
    buf.toList

  def listActiveQrCodes(): List[fulala.shared.QrCode] =
    val st = conn.prepareStatement(
      """SELECT q.*, t.label AS tableLabel, t.seats, t.floorId, f.name AS floorName
         FROM qr_codes q JOIN dining_tables t ON t.id = q.tableId
         LEFT JOIN floor_plans f ON f.id = t.floorId
         WHERE q.isActive = 1 ORDER BY f.sortOrder, t.sortOrder""")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.QrCode]()
    while rs.next() do buf += fulala.shared.QrCode(
      id = rs.getString("id"), tableId = optStr(rs, "tableId"), token = rs.getString("token"),
      url = optStr(rs, "url"), isActive = bool(rs.getInt("isActive")), createdAt = rs.getLong("createdAt"),
      rotatedAt = optLong(rs, "rotatedAt"), tableLabel = optStr(rs, "tableLabel"),
      seats = optInt(rs, "seats"), floorName = optStr(rs, "floorName"),
    )
    rs.close(); st.close()
    buf.toList

  // --- order numbering ------------------------------------------------------

  def nextOrderNumber(dayKey: String, channel: String): Int =
    val sel = conn.prepareStatement("SELECT counter FROM order_counters WHERE dayKey = ? AND channel = ?")
    sel.setString(1, dayKey); sel.setString(2, channel)
    val rs = sel.executeQuery()
    val next = if rs.next() then rs.getInt("counter") + 1 else 1
    rs.close(); sel.close()
    val up = conn.prepareStatement(
      "INSERT INTO order_counters (id, dayKey, channel, counter) VALUES (?,?,?,?) ON CONFLICT(dayKey, channel) DO UPDATE SET counter = ?")
    up.setString(1, s"$dayKey:$channel"); up.setString(2, dayKey); up.setString(3, channel); up.setInt(4, next); up.setInt(5, next)
    up.executeUpdate(); up.close()
    next

  def dayKeyNow(): String =
    new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date())

  // --- auth -----------------------------------------------------------------

  def getUserByEmail(email: String): Option[UserRow] =
    val st = conn.prepareStatement("SELECT * FROM users WHERE email = ?")
    st.setString(1, email)
    val rs = st.executeQuery()
    val u = if rs.next() then Some(rowToUser(rs)) else None
    rs.close(); st.close()
    u

  def getUserById(id: String): Option[UserRow] =
    val st = conn.prepareStatement("SELECT * FROM users WHERE id = ?")
    st.setString(1, id)
    val rs = st.executeQuery()
    val u = if rs.next() then Some(rowToUser(rs)) else None
    rs.close(); st.close()
    u

  private def rowToUser(rs: ResultSet): UserRow =
    UserRow(id = rs.getString("id"), email = rs.getString("email"), name = rs.getString("name"),
      passwordHash = rs.getString("passwordHash"), role = rs.getString("role"),
      isActive = bool(rs.getInt("isActive")), createdAt = rs.getLong("createdAt"), updatedAt = rs.getLong("updatedAt"))

  def createSession(s: SessionRow): Unit =
    val st = conn.prepareStatement("INSERT INTO sessions (id, userId, token, expiresAt, createdAt) VALUES (?,?,?,?,?)")
    st.setString(1, s.id); st.setString(2, s.userId); st.setString(3, s.token)
    st.setLong(4, s.expiresAt); st.setLong(5, s.createdAt); st.executeUpdate(); st.close()

  def getSessionByToken(token: String): Option[SessionRow] =
    val st = conn.prepareStatement("SELECT * FROM sessions WHERE token = ?")
    st.setString(1, token)
    val rs = st.executeQuery()
    val s = if rs.next() then Some(SessionRow(rs.getString("id"), rs.getString("userId"), rs.getString("token"), rs.getLong("expiresAt"), rs.getLong("createdAt"))) else None
    rs.close(); st.close()
    s

  def deleteSession(token: String): Unit =
    val st = conn.prepareStatement("DELETE FROM sessions WHERE token = ?")
    st.setString(1, token); st.executeUpdate(); st.close()

  // --- reservations ---------------------------------------------------------

  def listReservations(date: Option[String] = None, phone: Option[String] = None, status: Option[String] = None): List[ReservationRow] =
    val clauses = scala.collection.mutable.ListBuffer[String]()
    val vals = scala.collection.mutable.ListBuffer[Any]()
    date.foreach(d => { clauses += "date = ?"; vals += d })
    phone.foreach(p => { clauses += "phone = ?"; vals += p })
    status.foreach(s => { clauses += "status = ?"; vals += s })
    val where = if clauses.isEmpty then "" else s"WHERE ${clauses.mkString(" AND ")}"
    val st = conn.prepareStatement(s"SELECT * FROM reservations $where ORDER BY date, timeSlot")
    vals.zipWithIndex.foreach { case (v, i) => st.setString(i + 1, v.toString) }
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[ReservationRow]()
    while rs.next() do buf += rowToReservation(rs)
    rs.close(); st.close()
    buf.toList

  def insertReservation(r: ReservationRow): Unit =
    val st = conn.prepareStatement(
      """INSERT INTO reservations (id, reservationType, guestName, phone, email, partySize, date, timeSlot,
         endTime, eventType, specialRequests, status, tableId, createdAt, updatedAt)
         VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)""")
    import r.*
    st.setString(1, id); st.setString(2, reservationType); st.setString(3, guestName); st.setString(4, phone)
    setOptStr(st, 5, email); st.setInt(6, partySize); st.setString(7, date); st.setString(8, timeSlot)
    setOptStr(st, 9, endTime); setOptStr(st, 10, eventType); setOptStr(st, 11, specialRequests)
    st.setString(12, status); setOptStr(st, 13, tableId); st.setLong(14, createdAt); st.setLong(15, updatedAt)
    st.executeUpdate(); st.close()

  def updateReservationStatus(id: String, status: String): Unit =
    val st = conn.prepareStatement("UPDATE reservations SET status = ?, updatedAt = ? WHERE id = ?")
    st.setString(1, status); st.setLong(2, now()); st.setString(3, id); st.executeUpdate(); st.close()

  private def rowToReservation(rs: ResultSet): ReservationRow =
    ReservationRow(
      id = rs.getString("id"), reservationType = rs.getString("reservationType"),
      guestName = rs.getString("guestName"), phone = rs.getString("phone"), email = optStr(rs, "email"),
      partySize = rs.getInt("partySize"), date = rs.getString("date"), timeSlot = rs.getString("timeSlot"),
      endTime = optStr(rs, "endTime"), eventType = optStr(rs, "eventType"), specialRequests = optStr(rs, "specialRequests"),
      status = rs.getString("status"), tableId = optStr(rs, "tableId"), createdAt = rs.getLong("createdAt"), updatedAt = rs.getLong("updatedAt"),
    )

  def listFreeTables(date: String, timeSlot: String, partySize: Int): List[fulala.shared.DiningTable] =
    val st = conn.prepareStatement(
      """SELECT * FROM dining_tables WHERE isActive = 1 AND seats >= ? AND id NOT IN (
         SELECT tableId FROM reservations WHERE date = ? AND timeSlot = ? AND tableId IS NOT NULL
           AND status NOT IN ('cancelled', 'no_show')) ORDER BY seats""")
    st.setInt(1, partySize); st.setString(2, date); st.setString(3, timeSlot)
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[fulala.shared.DiningTable]()
    while rs.next() do buf += rowToTable(rs)
    rs.close(); st.close()
    buf.toList

  // --- gallery --------------------------------------------------------------

  def listGalleryImages(): List[GalleryImage] =
    val st = conn.prepareStatement("SELECT * FROM gallery_images ORDER BY sortOrder")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[GalleryImage]()
    while rs.next() do buf += GalleryImage(rs.getString("id"), optStr(rs, "title"), rs.getString("category"),
      rs.getString("url"), rs.getInt("sortOrder"), rs.getLong("createdAt"))
    rs.close(); st.close()
    buf.toList

  // Distinct gallery categories (mirrors Nuxt getGalleryCategories).
  def listGalleryCategories(): List[String] =
    val st = conn.prepareStatement("SELECT DISTINCT category FROM gallery_images ORDER BY category")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[String]()
    while rs.next() do buf += rs.getString("category")
    rs.close(); st.close()
    buf.toList

  // Display sections for a TV screen slug (mirrors Nuxt getDisplaySections).
  // config is JSON-encoded TEXT; returned as raw String for the client to parse.
  case class DisplaySection(id: String, slug: String, sortOrder: Int, config: String) derives ReadWriter
  def getDisplaySections(slug: String): List[DisplaySection] =
    val st = conn.prepareStatement("SELECT id, slug, sortOrder, config FROM display_sections WHERE slug = ? ORDER BY sortOrder")
    st.setString(1, slug)
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[DisplaySection]()
    while rs.next() do buf += DisplaySection(rs.getString("id"), rs.getString("slug"),
      rs.getInt("sortOrder"), rs.getString("config"))
    rs.close(); st.close()
    buf.toList

  // --- TV -------------------------------------------------------------------

  def listTvScreens(): List[TvScreen] =
    val st = conn.prepareStatement("SELECT * FROM tv_screens ORDER BY createdAt")
    val rs = st.executeQuery()
    val buf = scala.collection.mutable.ListBuffer[TvScreen]()
    while rs.next() do buf += TvScreen(rs.getString("slug"), rs.getString("title"), optStr(rs, "subtitle"),
      optStr(rs, "defaultCategory"), bool(rs.getInt("isTvScreen")), bool(rs.getInt("archived")),
      optStr(rs, "season"), rs.getLong("createdAt"))
    rs.close(); st.close()
    buf.toList

  def getTvScreen(slug: String): Option[TvScreen] =
    val st = conn.prepareStatement("SELECT * FROM tv_screens WHERE slug = ?")
    st.setString(1, slug)
    val rs = st.executeQuery()
    val s = if rs.next() then Some(TvScreen(rs.getString("slug"), rs.getString("title"), optStr(rs, "subtitle"),
      optStr(rs, "defaultCategory"), bool(rs.getInt("isTvScreen")), bool(rs.getInt("archived")),
      optStr(rs, "season"), rs.getLong("createdAt"))) else None
    rs.close(); st.close()
    s

  // --- settings -------------------------------------------------------------

  def getSetting(key: String): Option[String] =
    val st = conn.prepareStatement("SELECT value FROM settings WHERE key = ?")
    st.setString(1, key)
    val rs = st.executeQuery()
    val v = if rs.next() then Some(rs.getString("value")) else None
    rs.close(); st.close()
    v

  def setSetting(key: String, value: String): Unit =
    val st = conn.prepareStatement("INSERT INTO settings (key, value) VALUES (?,?) ON CONFLICT(key) DO UPDATE SET value = ?")
    st.setString(1, key); st.setString(2, value); st.setString(3, value); st.executeUpdate(); st.close()

  // --- canvas ----------------------------------------------------------------
  // Returns the published canvas doc JSON for a slug, or None (mirrors Nuxt
  // getCanvasDoc → only the PUBLISHED doc renders on the TV).
  def getCanvasDoc(slug: String): Option[String] =
    val st = conn.prepareStatement("SELECT doc FROM canvas_docs WHERE slug = ? AND published = 1")
    st.setString(1, slug)
    val rs = st.executeQuery()
    val doc = if rs.next() then Some(rs.getString("doc")) else None
    rs.close(); st.close()
    doc

  // --- id / token generation ------------------------------------------------

  def newId(): String = java.util.UUID.randomUUID().toString
  def newToken(): String = java.util.UUID.randomUUID().toString.replace("-", "").take(24)
end Repo
