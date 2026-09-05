// ============================================================================
// Client router — hash-based router mirroring the Nuxt pages/ structure. The
// Page ADT is the single source of truth for every route in the app; Main.scala
// maps each variant to its page component, Layouts.scala wraps pages in chrome.
//
// Public (no auth):
//   #/                     → Home              #/story            → Story
//   #/menu                 → MenuDisplay        #/contact          → Contact
//   #/catering             → Catering           #/gallery          → Gallery
//   #/reservations         → Reservations       #/reserve          → Reserve
//   #/reserve/:id          → ReserveFlow        #/member           → Member
//   #/account              → Account            #/tap              → Tap
//   #/fluid                → FluidIndex         #/canvas-demo      → CanvasDemo
//   #/t/:token             → Scan (QR landing)  #/order            → Order
//   #/order/:id            → Tracker            #/:slug            → TvScreen
//   #/preview/:slug        → TvPreview
// Admin (auth-gated):
//   #/admin                → Dashboard          #/admin/login      → Login
//   #/admin/board          → Board              #/admin/history    → History
//   #/admin/activity       → Activity           #/admin/analytics  → Analytics
//   #/admin/walk-in        → WalkIn             #/admin/operations → Operations
//   #/admin/qr             → Qr                 #/admin/seating    → Seating
//   #/admin/reservations   → AdminReservations  #/admin/stores     → Stores
//   #/admin/procurement    → Procurement        #/admin/menu       → MenuEditor
//   #/admin/displays       → Displays           #/admin/displays/:slug → DisplayCompose
//   #/admin/visual-builder → VisualBuilder      #/admin/preview    → Preview
//   #/admin/tv-preview/:slug → TvPreview          #/admin/events     → Events
//   #/admin/theme          → Theme              #/admin/layout     → Layout
//   #/admin/settings       → Settings           #/admin/gallery    → AdminGallery
//   #/admin/media          → Media              #/admin/schedule   → Schedule
//   #/admin/states         → States             #/admin/print      → Print
//   #/admin/nfc-cards      → NfcCards
// ============================================================================
package fulala.client

import com.raquo.laminar.api.L.*
import org.scalajs.dom

sealed trait Page
// --- public ---
case object Home extends Page
case object Story extends Page
case object MenuDisplay extends Page
case object Contact extends Page
case object Catering extends Page
case object Gallery extends Page
case object Reservations extends Page
case object Reserve extends Page
case class ReserveFlow(id: String) extends Page
case object Member extends Page
case object Account extends Page
case object Tap extends Page
case object FluidIndex extends Page
case object CanvasDemo extends Page
case class Scan(token: String) extends Page
case object Order extends Page
case class Tracker(orderId: String) extends Page
case class TvScreen(slug: String) extends Page
case class TvPreview(slug: String) extends Page
// --- admin ---
case object Dashboard extends Page
case object Login extends Page
case object Board extends Page
case object History extends Page
case object Activity extends Page
case object Analytics extends Page
case object WalkIn extends Page
case object Operations extends Page
case object Qr extends Page
case object Seating extends Page
case object AdminReservations extends Page
case object Stores extends Page
case object Procurement extends Page
case object MenuEditor extends Page
case object Displays extends Page
case class DisplayCompose(slug: String) extends Page
case object VisualBuilder extends Page
case object Preview extends Page
case object Events extends Page
case object Theme extends Page
case object Layout extends Page
case object Settings extends Page
case object AdminGallery extends Page
case object Media extends Page
case object Schedule extends Page
case object States extends Page
case object Print extends Page
case object NfcCards extends Page
// --- fallback ---
case object NotFound extends Page

object Router:
  private def parse(raw: String): Page =
    val hash = if raw.startsWith("#") then raw.drop(1) else raw
    val path = hash.split("\\?", 2)(0).stripPrefix("/")
    // Admin routes are detected first so their prefixes don't collide with /:slug.
    val adminPrefix = path.startsWith("admin/")
    val segs = path.split("/").filter(_.nonEmpty).toList
    segs match
      // --- admin ---
      case "admin" :: Nil => Dashboard
      case "admin" :: "login" :: Nil => Login
      case "admin" :: "board" :: Nil => Board
      case "admin" :: "history" :: Nil => History
      case "admin" :: "activity" :: Nil => Activity
      case "admin" :: "analytics" :: Nil => Analytics
      case "admin" :: "walk-in" :: Nil => WalkIn
      case "admin" :: "operations" :: Nil => Operations
      case "admin" :: "qr" :: Nil => Qr
      case "admin" :: "seating" :: Nil => Seating
      case "admin" :: "reservations" :: Nil => AdminReservations
      case "admin" :: "stores" :: Nil => Stores
      case "admin" :: "procurement" :: Nil => Procurement
      case "admin" :: "menu" :: Nil => MenuEditor
      case "admin" :: "displays" :: Nil => Displays
      case "admin" :: "displays" :: slug :: Nil => DisplayCompose(slug)
      case "admin" :: "visual-builder" :: Nil => VisualBuilder
      case "admin" :: "preview" :: Nil => Preview
      case "admin" :: "tv-preview" :: slug :: Nil => TvPreview(slug)
      case "admin" :: "events" :: Nil => Events
      case "admin" :: "theme" :: Nil => Theme
      case "admin" :: "layout" :: Nil => Layout
      case "admin" :: "settings" :: Nil => Settings
      case "admin" :: "gallery" :: Nil => AdminGallery
      case "admin" :: "media" :: Nil => Media
      case "admin" :: "schedule" :: Nil => Schedule
      case "admin" :: "states" :: Nil => States
      case "admin" :: "print" :: Nil => Print
      case "admin" :: "nfc-cards" :: Nil => NfcCards
      case _ if adminPrefix => NotFound
      // --- public ---
      case Nil => Home
      case "story" :: Nil => Story
      case "menu" :: Nil => MenuDisplay
      case "contact" :: Nil => Contact
      case "catering" :: Nil => Catering
      case "gallery" :: Nil => Gallery
      case "reservations" :: Nil => Reservations
      case "reserve" :: Nil => Reserve
      case "reserve" :: id :: Nil => ReserveFlow(id)
      case "member" :: Nil => Member
      case "account" :: Nil => Account
      case "tap" :: Nil => Tap
      case "fluid" :: Nil => FluidIndex
      case "canvas-demo" :: Nil => CanvasDemo
      case "t" :: token :: Nil => Scan(token)
      case "order" :: Nil => Order
      case "order" :: id :: Nil => Tracker(id)
      case "preview" :: slug :: Nil => TvPreview(slug)
      case slug :: Nil => TvScreen(slug)
      case _ => NotFound

  private def render(page: Page): String = page match
    case Home => "#/"
    case Story => "#/story"
    case MenuDisplay => "#/menu"
    case Contact => "#/contact"
    case Catering => "#/catering"
    case Gallery => "#/gallery"
    case Reservations => "#/reservations"
    case Reserve => "#/reserve"
    case ReserveFlow(id) => s"#/reserve/$id"
    case Member => "#/member"
    case Account => "#/account"
    case Tap => "#/tap"
    case FluidIndex => "#/fluid"
    case CanvasDemo => "#/canvas-demo"
    case Scan(token) => s"#/t/$token"
    case Order => "#/order"
    case Tracker(id) => s"#/order/$id"
    case TvScreen(slug) => s"#/$slug"
    case TvPreview(slug) => s"#/preview/$slug"
    case Dashboard => "#/admin"
    case Login => "#/admin/login"
    case Board => "#/admin/board"
    case History => "#/admin/history"
    case Activity => "#/admin/activity"
    case Analytics => "#/admin/analytics"
    case WalkIn => "#/admin/walk-in"
    case Operations => "#/admin/operations"
    case Qr => "#/admin/qr"
    case Seating => "#/admin/seating"
    case AdminReservations => "#/admin/reservations"
    case Stores => "#/admin/stores"
    case Procurement => "#/admin/procurement"
    case MenuEditor => "#/admin/menu"
    case Displays => "#/admin/displays"
    case DisplayCompose(slug) => s"#/admin/displays/$slug"
    case VisualBuilder => "#/admin/visual-builder"
    case Preview => "#/admin/preview"
    case Events => "#/admin/events"
    case Theme => "#/admin/theme"
    case Layout => "#/admin/layout"
    case Settings => "#/admin/settings"
    case AdminGallery => "#/admin/gallery"
    case Media => "#/admin/media"
    case Schedule => "#/admin/schedule"
    case States => "#/admin/states"
    case Print => "#/admin/print"
    case NfcCards => "#/admin/nfc-cards"
    case NotFound => "#/"

  private val pageVar: Var[Page] = Var(parse(dom.window.location.hash))

  val pageSignal: Signal[Page] = pageVar.signal

  /** Imperative current-page read (Signal.now() is protected outside airstream). */
  def currentPageNow(): Page = pageVar.now()

  dom.window.addEventListener("hashchange", _ =>
    val p = parse(dom.window.location.hash)
    if p != pageVar.now() then pageVar.set(p)
  )

  private def write(page: Page, replace: Boolean): Unit =
    val url = render(page)
    if replace then dom.window.history.replaceState(null, "", url)
    else dom.window.history.pushState(null, "", url)
    val p = parse(dom.window.location.hash)
    if p != pageVar.now() then pageVar.set(p)

  def push(page: Page): Unit = write(page, replace = false)
  def replace(page: Page): Unit = write(page, replace = true)

  // --- convenience navigators (used by pages) ---
  def goToOrder(): Unit = push(Order)
  def goToTracker(id: String): Unit = push(Tracker(id))
  def goToLogin(): Unit = push(Login)
  def goToAdmin(): Unit = push(Dashboard)
  def goHome(): Unit = push(Home)
  def goToStory(): Unit = push(Story)
  def goToMenu(): Unit = push(MenuDisplay)
  def goTo(slug: String): Unit = push(TvScreen(slug))

  /** True for any route under #/admin (the auth-gated surface). */
  def isAdmin(page: Page): Boolean = page match
    case Login | NotFound => false
    case _ =>
      val r = render(page)
      r.startsWith("#/admin")
end Router
