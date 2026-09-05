// ============================================================================
// Client-side state — faithful port of the Nuxt composables. Each store is a
// Laminar singleton mirroring its TS counterpart so the two codebases stay
// navigable 1:1:
//   TableSession  ← useTableSession.ts   (QR session token carrier)
//   Dishes        ← useDishes.ts         (menu catalog, single source of truth)
//   Cart          ← useCart.ts           (order draft; server prices everything)
//   Locale        ← useLocale.ts         (i18n + currency)
// ============================================================================
package fulala.client.state

import com.raquo.laminar.api.L.*
import com.raquo.airstream.core.Signal
import org.scalajs.dom
import upickle.default.*
import fulala.client.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global
import fulala.shared.{DishCategory, CreateOrderRequest, OrderLine, OrderTracker}

// --- table session ----------------------------------------------------------
// Holds the guest's table-session token from QR scan to checkout so POST
// /api/order can bind the order to the table.
object TableSession:
  private val tokenVar = Var[String]("")
  private val labelVar = Var[String]("")

  val token: Signal[String] = tokenVar.signal
  val tableLabel: Signal[String] = labelVar.signal

  // Imperative current-value read (Signal.now() is protected outside the airstream package).
  def tokenNow(): String = tokenVar.now()

  def setSession(t: String, label: String = ""): Unit =
    tokenVar.set(t); labelVar.set(label)

  def clear(): Unit = tokenVar.set(""); labelVar.set("")

// --- dishes / menu catalog --------------------------------------------------
// Single source of truth for all food data. Fetch once, use everywhere.
object Dishes:
  private val categoriesVar = Var[List[fulala.shared.Category]](Nil)
  private val itemsVar = Var[List[fulala.shared.MenuItem]](Nil)
  private val loadedVar = Var[Boolean](false)
  private val loadingVar = Var[Boolean](false)

  val categories: Signal[List[fulala.shared.Category]] = categoriesVar.signal
  val items: Signal[List[fulala.shared.MenuItem]] = itemsVar.signal
  val loaded: Signal[Boolean] = loadedVar.signal
  val loading: Signal[Boolean] = loadingVar.signal

  val byCategory: Signal[List[DishCategory]] =
    Signal.combine(categoriesVar.signal, itemsVar.signal).map { case (cats, items) =>
      cats.map(c => DishCategory(c, items.filter(i => i.categoryId == c.id && i.archivedAt.isEmpty).sortBy(_.sortOrder)))
    }

  def load(force: Boolean = false): Unit =
    if loadedVar.now() && !force then return
    if loadingVar.now() then return
    loadingVar.set(true)
    val req = dom.fetch("/api/menu")
      .toFuture
      .flatMap(_.text().toFuture)
      .map(s => read[List[DishCategory]](s))
    req.foreach { data =>
      categoriesVar.set(data.map(_.category))
      itemsVar.set(data.flatMap(_.items))
      loadedVar.set(true)
      loadingVar.set(false)
    }
    req.failed.foreach { _ =>
      loadingVar.set(false)
    }

// --- cart -------------------------------------------------------------------
// Client-side order draft. Server computes every price — unitPrice here is
// only for display and is discarded on the wire.
case class CartLine(
  id: String, menuItemId: String, name: String, unitPrice: Int,
  quantity: Int, options: List[OrderLine] = Nil, note: Option[String] = None,
  signatureEmoji: Option[String] = None,
)

object Cart:
  private val linesVar = Var[List[CartLine]](Nil)

  val lines: Signal[List[CartLine]] = linesVar.signal
  val count: Signal[Int] = linesVar.signal.map(_.map(_.quantity).sum)
  val subtotal: Signal[Int] = linesVar.signal.map(_.map(l => l.unitPrice * l.quantity).sum)
  val isEmpty: Signal[Boolean] = linesVar.signal.map(_.isEmpty)

  // Imperative current-value reads (Signal.now() is protected outside the airstream package).
  def countNow(): Int = linesVar.now().map(_.quantity).sum
  def subtotalNow(): Int = linesVar.now().map(l => l.unitPrice * l.quantity).sum

  def add(item: fulala.shared.MenuItem): Unit =
    val existing = linesVar.now().find(l => l.menuItemId == item.id && l.options.isEmpty && l.note.isEmpty)
    existing match
      case Some(l) => linesVar.set(linesVar.now().map(x => if x == l then x.copy(quantity = x.quantity + 1) else x))
      case None =>
        linesVar.set(linesVar.now() :+
          CartLine(UUID.randomUUID(), item.id, item.name, item.price, 1, signatureEmoji = item.signatureEmoji))

  def remove(id: String): Unit = linesVar.set(linesVar.now().filterNot(_.id == id))

  def setQuantity(id: String, q: Int): Unit =
    if q <= 0 then remove(id)
    else linesVar.set(linesVar.now().map(l => if l.id == id then l.copy(quantity = q) else l))

  def setLineNote(id: String, note: String): Unit =
    linesVar.set(linesVar.now().map(l => if l.id == id then l.copy(note = Option(note).filter(_.nonEmpty)) else l))

  def clear(): Unit = linesVar.set(Nil)

  /** Build the wire request — strips display-only fields, server reprices. */
  def toRequest(tableToken: Option[String], note: Option[String]): CreateOrderRequest =
    CreateOrderRequest(
      lines = linesVar.now().map(l => OrderLine(l.id, l.menuItemId, l.name, l.unitPrice, l.quantity, Nil, l.note)),
      tableToken = tableToken,
      note = note,
    )

// --- locale -----------------------------------------------------------------
object LocaleStore:
  private val localeVar = Var[String]("en")
  val locale: Signal[String] = localeVar.signal
  def setLocale(l: String): Unit = localeVar.set(l)
  def t(key: String, fallback: String): Signal[String] =
    localeVar.signal.map(loc => I18n.t(loc, key, fallback))
  def money(amountCzk: Int): String = I18n.money(localeVar.now(), amountCzk)
