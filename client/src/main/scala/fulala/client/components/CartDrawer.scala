// ============================================================================
// CartDrawer — slide-up checkout. Faithful port of the Nuxt CartDrawer.vue.
// Shows cart lines with qty controls, an order note, the total, and a
// "Place order" button that POSTs /api/order then redirects to the tracker.
// ============================================================================
package fulala.client.components

import com.raquo.laminar.api.L.*
import com.raquo.laminar.api.features.unitArrows
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global
import fulala.client.state.*

object CartDrawer:
  def apply(openVar: Var[Boolean], goTracker: String => Unit): HtmlElement =
    val noteVar = Var("")
    val placingVar = Var(false)
    val errorVar = Var(Option.empty[String])

    div(
      cls := "cart-overlay",
      onClick --> openVar.set(false),
      div(cls := "cart-panel", onClick.stopPropagation --> { () },
        // handle
        div(cls := "cart-handle", div(cls := "cart-handle-bar")),
        // header
        div(cls := "cart-header",
          h2(cls := "cart-title", "Your order"),
          button(cls := "cart-close", "✕", onClick --> openVar.set(false)),
        ),

        // lines
        div(cls := "cart-lines",
          children <-- Cart.lines.signal.map(_.map(renderLine)),
        ),

        // order note
        div(cls := "cart-ordernote",
          textArea(
            cls := "cart-ordernote-input",
            placeholder := "Allergies, birthday, special requests…",
            rows := 2,
            controlled(
              value <-- noteVar.signal,
              onInput.mapToValue --> noteVar.writer,
            ),
          ),
        ),

        // footer
        div(cls := "cart-footer",
          div(cls := "cart-total-row",
            span(cls := "cart-total-label", "Total"),
            span(cls := "cart-total-amount", LocaleStore.money(Cart.subtotalNow())),
          ),
          button(
            cls := "btn",
            disabled <-- placingVar.signal,
            child.text <-- placingVar.signal.map(if _ then "Placing…" else s"Place order · ${LocaleStore.money(Cart.subtotalNow())}"),
            onClick.preventDefault --> { placeOrder(noteVar, placingVar, errorVar, goTracker, openVar) },
          ),
          p(cls := "cart-footer-hint", "Pay at counter after dining"),
        ),

        // error
        child.maybe <-- errorVar.signal.map(_.map(msg =>
          div(cls := "cart-error", s"⚠ $msg"),
        )),
      ),
    )

  private def renderLine(line: CartLine): HtmlElement =
    div(cls := "cart-line",
      div(cls := "cart-line-main",
        span(cls := "cart-line-emoji", line.signatureEmoji.getOrElse("🍽️")),
        div(cls := "cart-line-info", span(cls := "cart-line-name", line.name)),
        div(cls := "cart-line-right",
          div(cls := "cart-line-qty",
            button(cls := "cart-qty-btn", "−", onClick.preventDefault --> { Cart.setQuantity(line.id, line.quantity - 1) }),
            span(cls := "cart-qty-num", line.quantity),
            button(cls := "cart-qty-btn cart-qty-plus", "+", onClick.preventDefault --> { Cart.setQuantity(line.id, line.quantity + 1) }),
          ),
          span(cls := "cart-line-price", LocaleStore.money(line.unitPrice * line.quantity)),
        ),
      ),
    )

  private def placeOrder(noteVar: Var[String], placingVar: Var[Boolean],
      errorVar: Var[Option[String]], goTracker: String => Unit, openVar: Var[Boolean]): Unit =
    if Cart.countNow() == 0 || placingVar.now() then return
    placingVar.set(true)
    errorVar.set(None)
    val req = Cart.toRequest(TableSession.tokenNow() match { case "" => None; case t => Some(t) }, noteVar.now() match { case "" => None; case n => Some(n) })
    val body = write(req)
    val fut = Api.post[Map[String, String]]("/api/order", body)
    fut.foreach { resp =>
      val orderId = resp.getOrElse("orderId", "")
      Cart.clear()
      noteVar.set("")
      placingVar.set(false)
      openVar.set(false)
      goTracker(orderId)
    }
    fut.failed.foreach { e =>
      placingVar.set(false)
      errorVar.set(Some(e.getMessage))
    }
end CartDrawer
