// ============================================================================
// Server-side row models — lightweight structs for auth, sessions, and other
// entities that never cross the wire as-is (unlike the shared domain types).
// Kept separate from Domain.scala (which is cross-compiled JVM+JS) so the
// client never pulls in server-only concepts.
// ============================================================================
package fulala.server

import upickle.default.ReadWriter

case class UserRow(
  id: String,
  email: String,
  name: String,
  passwordHash: String,
  role: String,
  isActive: Boolean,
  createdAt: Long,
  updatedAt: Long,
) derives ReadWriter

case class SessionRow(
  id: String,
  userId: String,
  token: String,
  expiresAt: Long,
  createdAt: Long,
) derives ReadWriter

case class TableSession(
  id: String,
  tableId: Option[String],
  token: String,
  status: String,
  dayKey: Option[String],
  openedAt: Long,
  closedAt: Option[Long],
) derives ReadWriter

case class ReservationRow(
  id: String,
  reservationType: String,
  guestName: String,
  phone: String,
  email: Option[String],
  partySize: Int,
  date: String,
  timeSlot: String,
  endTime: Option[String],
  eventType: Option[String],
  specialRequests: Option[String],
  status: String,
  tableId: Option[String],
  createdAt: Long,
  updatedAt: Long,
) derives ReadWriter

case class GalleryImage(
  id: String,
  title: Option[String],
  category: String,
  url: String,
  sortOrder: Int,
  createdAt: Long,
) derives ReadWriter

case class TvScreen(
  slug: String,
  title: String,
  subtitle: Option[String],
  defaultCategory: Option[String],
  isTvScreen: Boolean,
  archived: Boolean,
  season: Option[String],
  createdAt: Long,
) derives ReadWriter

/** Active table joined with its active QR token (staff-facing list). */
case class ActiveTableToken(id: String, label: String, seats: Int, token: Option[String]) derives ReadWriter

/** Response for a freshly-placed order. */
case class OrderCreated(orderId: String, total: Int, status: String) derives ReadWriter

// --- gallery ----------------------------------------------------------------
case class CategoryName(name: String) derives ReadWriter
case class GalleryResponse(images: List[GalleryImage], categories: List[CategoryName]) derives ReadWriter

// --- TV signage -------------------------------------------------------------
case class TvScreenView(title: String, subtitle: Option[String]) derives ReadWriter
// A display section with its config map + resolved menu items (for menu-category sections).
case class TvSectionView(id: String, config: Map[String, String], items: List[fulala.shared.MenuItem]) derives ReadWriter
case class TvResponse(screen: TvScreenView, sections: List[TvSectionView], liveDoc: Option[String], displayActive: Boolean) derives ReadWriter
