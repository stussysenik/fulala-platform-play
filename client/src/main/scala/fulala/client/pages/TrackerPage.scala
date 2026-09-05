// ============================================================================
// /order/:id — live order tracker. Faithful port of the Nuxt
// pages/order/[id].vue. Polls GET /api/orders/:id every 5s and renders a
// 4-stage progress rail (Received → Cooking → Ready → Served).
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import com.raquo.laminar.api.features.unitArrows
import com.raquo.airstream.core.Signal
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global
import fulala.client.state.*
import fulala.shared.OrderTracker

object TrackerPage:
  private case class Step(key: String, icon: String, en: String)
  private val steps = List(
    Step("new", "📝", "Received"),
    Step("preparing", "🍳", "Cooking"),
    Step("ready", "🔔", "Ready"),
    Step("served", "✨", "Served"),
  )

  def apply(orderId: String, newOrder: () => Unit): HtmlElement =
    val orderVar = Var(Option.empty[OrderTracker])
    val loadingVar = Var(true)
    val errorVar = Var(false)

    def stageIndex(status: String): Int = status match
      case "ready" | "collected" => 2
      case "served"              => 3
      case "preparing"           => 1
      case _                     => 0

    def load(): Unit =
      val fut = Api.get[OrderTracker](s"/api/orders/$orderId")
      fut.foreach { o =>
        orderVar.set(Some(o))
        errorVar.set(false)
        loadingVar.set(false)
        if List("served", "collected", "cancelled").contains(o.status) then ()
      }
      fut.failed.foreach { _ =>
        errorVar.set(true)
        loadingVar.set(false)
      }

    // Poll every 5s while mounted.
    val timer = EventStream.periodic(5000).foreach(_ => load())(unsafeWindowOwner)
    val _ = EventStream.fromValue(()).foreach(_ => load())(unsafeWindowOwner)

    div(
      cls := "tracker",
      cls("is-ready") <-- orderVar.signal.map(_.exists(_.status == "ready")),
      cls("is-served") <-- orderVar.signal.map(_.exists(o => o.status == "served" || o.status == "collected")),

      div(cls := "tracker-card",
        // loading
        child.maybe <-- Signal.combine(loadingVar.signal, orderVar.signal).map {
          case (true, None) => Some(div(cls := "tracker-loading", div(cls := "spinner"), p(cls := "muted", "Loading order…")))
          case _ => None
        },
        // error
        child.maybe <-- Signal.combine(errorVar.signal, orderVar.signal).map {
          case (true, None) => Some(div(cls := "tracker-error", p(cls := "muted", "Order not found."), button(cls := "btn", "Start new order", onClick --> { newOrder() })))
          case _ => None
        },
        // order
        child.maybe <-- orderVar.signal.map(_.map { o =>
          val idx = stageIndex(o.status)
          val headline = List(
            ("Received", "Your order has been sent to the kitchen"),
            ("Cooking", "The kitchen is preparing your dishes"),
            ("Ready", "Your order is ready to be served"),
            ("Served", "Enjoy your meal!"),
          )(idx)
          div(
            // header
            div(cls := "tracker-header",
              span(cls := "tracker-brand", "FULALA"),
              span(cls := "tracker-ref", o.id.take(6).toUpperCase),
            ),
            // hero
            div(cls := "tracker-hero",
              div(cls := "tracker-icon", cls("pulse") := (o.status == "ready"), steps(idx).icon),
              h1(cls := "tracker-title", headline._1),
              p(cls := "tracker-sub", headline._2),
              o.tableLabel.map(t => span(cls := "tracker-table", s"Table $t")),
            ),
            // progress rail
            ol(cls := "tracker-rail",
              steps.zipWithIndex.map { case (s, i) =>
                li(
                  cls := "tracker-step",
                  cls("done") := (i < idx),
                  cls("current") := (i == idx),
                  span(cls := "tracker-node", if i < idx then "✓" else s.icon),
                  span(cls := "tracker-step-label", s.en),
                )
              },
            ),
            // lines
            div(cls := "tracker-lines",
              o.lines.map(l =>
                div(cls := "tracker-line",
                  span(cls := "tracker-line-qty", s"${l.quantity}×"),
                  span(cls := "tracker-line-name", l.name),
                  span(cls := "tracker-line-price", LocaleStore.money(l.unitPrice * l.quantity)),
                ),
              ),
              div(cls := "tracker-line tracker-line-total",
                span(cls := "tracker-line-name", "Total"),
                span(cls := "tracker-line-price", LocaleStore.money(o.total)),
              ),
            ),
            // payment badge
            if o.refunded then div(cls := "tracker-badge tracker-badge-refunded", "↩︎ Refunded")
            else if o.paid then div(cls := "tracker-badge tracker-badge-paid", "✅ Paid")
            else emptyNode,
            // action
            button(cls := "tracker-btn", "Order more", onClick --> { newOrder() }),
          )
        }),
      ),
    )
end TrackerPage
