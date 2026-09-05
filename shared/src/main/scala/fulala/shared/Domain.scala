// ============================================================================
// Shared domain — cross-compiled for both JVM (server) and JS (client).
// These types are the single source of truth for the API contract: uPickle
// derives the JSON codec once, so client and server can never drift.
// ============================================================================
package fulala.shared

import upickle.default.*

// --- locale -----------------------------------------------------------------

opaque type Locale = String
object Locale:
  inline def apply(v: String): Locale = v
  extension (l: Locale) inline def raw: String = l

val LOCALES: List[String] = List("en", "cs", "zh", "de")

// --- enums ------------------------------------------------------------------

opaque type OrderStatus = String
object OrderStatus:
  val all = List("pending", "confirmed", "preparing", "ready", "served", "collected", "cancelled")
  extension (s: OrderStatus) inline def raw: String = s
  inline def apply(v: String): OrderStatus = v

opaque type Role = String
object Role:
  inline def apply(v: String): Role = v
  extension (r: Role) inline def raw: String = r

// --- catalog ----------------------------------------------------------------

case class Category(
  id: String,
  name: String,
  displayName: String,
  displayNameLocal: Option[String] = None,
  subtitle: Option[String] = None,
  sortOrder: Int = 0,
  isActive: Boolean = true,
) derives ReadWriter

case class MenuItem(
  id: String,
  name: String,
  description: Option[String] = None,
  price: Int,
  categoryId: String,
  isAvailable: Boolean = true,
  archivedAt: Option[Long] = None,
  sortOrder: Int = 0,
  imageUrl: Option[String] = None,
  allergens: List[String] = Nil,
  nameLocal: Option[String] = None,
  nameChinese: Option[String] = None,
  nameGerman: Option[String] = None,
  signatureEmoji: Option[String] = None,
  quantity: Option[String] = None,
  isSweet: Boolean = false,
  isFeatured: Boolean = false,
  isGlutenFree: Boolean = false,
  dietaryTags: List[String] = Nil,
) derives ReadWriter

case class DishCategory(category: Category, items: List[MenuItem]) derives ReadWriter

// --- orders -----------------------------------------------------------------

case class OrderLineOption(groupKey: String, value: String) derives ReadWriter

case class OrderLine(
  id: String,
  menuItemId: String,
  name: String,
  unitPrice: Int,
  quantity: Int,
  options: List[OrderLineOption] = Nil,
  note: Option[String] = None,
) derives ReadWriter

case class Payment(
  id: String,
  tender: String,
  amount: Int,
  status: String,
  createdAt: Long,
  externalRef: Option[String] = None,
) derives ReadWriter

case class Order(
  id: String,
  orderType: String,
  fulfilment: Option[String] = None,
  status: String,
  channel: String,
  tableToken: Option[String] = None,
  customerName: Option[String] = None,
  customerPhone: Option[String] = None,
  deliveryAddress: Option[String] = None,
  fulfilAt: Option[Long] = None,
  lines: List[OrderLine] = Nil,
  payments: List[Payment] = Nil,
  subtotal: Int = 0,
  tax: Int = 0,
  total: Int = 0,
  note: Option[String] = None,
  createdBy: String,
  createdAt: Long,
  dueAt: Long,
) derives ReadWriter

// --- QR / seating -----------------------------------------------------------

case class QrCode(
  id: String,
  tableId: Option[String],
  token: String,
  url: Option[String],
  isActive: Boolean,
  createdAt: Long,
  rotatedAt: Option[Long] = None,
  tableLabel: Option[String] = None,
  seats: Option[Int] = None,
  floorName: Option[String] = None,
) derives ReadWriter

case class DiningTable(
  id: String,
  floorId: Option[String],
  label: String,
  seats: Int,
  status: String,
  posX: Option[Double] = None,
  posY: Option[Double] = None,
  sortOrder: Int = 0,
  isActive: Boolean = true,
) derives ReadWriter

case class FloorPlan(
  id: String,
  name: String,
  level: Option[String] = None,
  sortOrder: Int = 0,
  isActive: Boolean = true,
) derives ReadWriter

// --- API payloads -----------------------------------------------------------

case class ScanResult(
  table: ScanTable,
  session: ScanSession,
  isNew: Boolean,
) derives ReadWriter
case class ScanTable(id: String, label: String, seats: Int, status: String) derives ReadWriter
case class ScanSession(token: String) derives ReadWriter

case class CreateOrderRequest(
  lines: List[OrderLine],
  tableToken: Option[String] = None,
  customerName: Option[String] = None,
  note: Option[String] = None,
) derives ReadWriter

case class OrderTracker(
  id: String,
  status: String,
  channel: String,
  dailyNumber: Option[Int],
  dayKey: Option[String],
  tableLabel: Option[String],
  lines: List[OrderLine],
  subtotal: Int,
  tax: Int,
  total: Int,
  createdAt: Long,
  paid: Boolean,
  refunded: Boolean,
) derives ReadWriter
