// ============================================================================
// Contact (fulala.cz/contact) — info + form + FAQ, dense single-viewport.
// Faithful port of the Nuxt pages/contact.vue: form states idle/sending/
// success/error, simulated submit, 4 FAQ cards.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L._
import com.raquo.laminar.api.features.unitArrows
import fulala.client.state.LocaleStore
import org.scalajs.dom

object ContactPage:
  private type FormState = String // "idle" | "sending" | "success" | "error"

  private case class Faq(qKey: String, aKey: String)

  def apply(): HtmlElement =
    val formStateVar = Var[FormState]("idle")
    val nameVar = Var("")
    val emailVar = Var("")
    val subjectVar = Var("")
    val messageVar = Var("")

    val faqs = List(
      Faq("contact.faq1q", "contact.faq1a"),
      Faq("contact.faq2q", "contact.faq2a"),
      Faq("contact.faq3q", "contact.faq3a"),
      Faq("contact.faq4q", "contact.faq4a"),
    )

    def submit(): Unit =
      formStateVar.set("sending")
      // Simulated async submit (mirrors Nuxt setTimeout 1500ms → success).
      val _ = dom.window.setTimeout(() => formStateVar.set("success"), 1500)

    def resetForm(): Unit =
      nameVar.set(""); emailVar.set(""); subjectVar.set(""); messageVar.set("")
      formStateVar.set("idle")

    val sending = formStateVar.signal.map(_ == "sending")

    div(cls := "contact-page",
      // header
      headerTag(cls := "contact-header",
        h1(cls := "contact-title", child.text <-- LocaleStore.t("contact.title", "Find Us")),
        p(cls := "contact-sub", child.text <-- LocaleStore.t("contact.subtitle", "")),
      ),

      // two columns: info + form
      div(cls := "contact-cols",
        // info
        div(cls := "contact-info",
          h2(cls := "contact-info-title", child.text <-- LocaleStore.t("contact.info", "Contact Info")),
          contactBlock("📍", "contact.address", "contact.addressValue", "Kostečná 121/3, Staré Město, Prague",
            Some("contact.addressSubtext"), Some("110 00 Praha 1"),
            href = Some("https://maps.app.goo.gl/mE8kQm8nSKFb5P2H7")),
          contactBlock("⏰", "contact.hours", "contact.hoursValue", "Mon–Sun 11:00 – 22:00",
            Some("contact.hoursClosed"), Some("Open daily"), href = None),
          div(cls := "contact-block",
            span(cls := "contact-block-icon", "📧"),
            div(cls := "contact-block-body",
              p(cls := "contact-block-label", child.text <-- LocaleStore.t("contact.email", "Email")),
              a(cls := "contact-block-value contact-block-link", href := "mailto:ahoj@fulala.cz", "ahoj@fulala.cz"),
            ),
          ),
          // map embed
          div(cls := "contact-map",
            iframe(
              title := "FULALA location",
              src := "https://www.google.com/maps?q=50.0892311,14.4202074&z=17&output=embed",
              width := "100%", height := "200", border := 0, loading := "lazy",
            ),
          ),
        ),

        // form
        div(cls := "contact-form-wrap",
          h2(cls := "contact-form-title", child.text <-- LocaleStore.t("contact.sendMessage", "Send a Message")),

          // success state
          child <-- formStateVar.signal.map {
            case "success" =>
              div(cls := "contact-success",
                div(cls := "contact-success-icon", "🎉"),
                h3(cls := "contact-success-title", child.text <-- LocaleStore.t("contact.messageSent", "Message sent!")),
                p(cls := "contact-success-desc", child.text <-- LocaleStore.t("contact.messageSentDesc", "")),
                button(cls := "btn-secondary", onClick.preventDefault --> { resetForm() },
                  child.text <-- LocaleStore.t("contact.sendAnother", "Send another")),
              )
            case _ => emptyNode
          },

          // form (idle / sending / error)
          child.maybe <-- formStateVar.signal.map {
            case "success" => None
            case state =>
              val isSending = state == "sending"
              Some(form(
                labelField("contact-name", "contact.yourName", "contact.namePlaceholder", nameVar, disabled = isSending),
                labelField("contact-email", "contact.emailLabel", "contact.emailPlaceholder", emailVar, disabled = isSending, typ = "email"),
                labelSelect("contact-subject", "contact.subject", "contact.selectTopic", subjectVar, disabled = isSending),
                labelTextarea("contact-message", "contact.message", "contact.messagePlaceholder", messageVar, disabled = isSending),
                button(cls := "btn-primary contact-submit", typ := "submit", disabled(isSending),
                  child.text <-- sending.map(s => if s then s"${LocaleStore.t("contact.sending", "Sending…")}" else LocaleStore.t("contact.sendBtn", "Send message")),
                ),
              ))
          },
        ),
      ),

      // FAQ
      div(cls := "contact-faq",
        h2(cls := "contact-faq-title", child.text <-- LocaleStore.t("contact.commonQuestions", "Common Questions")),
        div(cls := "contact-faq-grid",
          faqs.map { f =>
            div(cls := "contact-faq-card",
              h3(cls := "contact-faq-q", child.text <-- LocaleStore.t(f.qKey, f.qKey)),
              p(cls := "contact-faq-a", child.text <-- LocaleStore.t(f.aKey, f.aKey)),
            )
          },
        ),
      ),
    )

  // --- field helpers ---------------------------------------------------------
  private def contactBlock(icon: String, labelKey: String, valueKey: String, valueFallback: String,
      subKey: Option[String], subFallback: Option[String], href: Option[String]): HtmlElement =
    div(cls := "contact-block",
      span(cls := "contact-block-icon", icon),
      div(cls := "contact-block-body",
        p(cls := "contact-block-label", child.text <-- LocaleStore.t(labelKey, labelKey)),
        href match
          case Some(url) => a(cls := "contact-block-value contact-block-link", href := url,
              child.text <-- LocaleStore.t(valueKey, valueFallback))
          case None      => p(cls := "contact-block-value", child.text <-- LocaleStore.t(valueKey, valueFallback)),
        subKey.zip(subFallback).map { case (k, fb) =>
          p(cls := "contact-block-sub", child.text <-- LocaleStore.t(k, fb))
        },
      ),
    )

  private def labelField(id: String, labelKey: String, placeholderKey: String, v: Var[String],
      disabled: Boolean, typ: String = "text"): HtmlElement =
    div(cls := "field",
      label(cls := "field-label", forId := id, child.text <-- LocaleStore.t(labelKey, labelKey)),
      input(id := id, typ := typ, name := id, disabled(disabled),
        placeholder := LocaleStore.t(placeholderKey, placeholderKey).now(),
        controlled(value <-- v.signal, onInput.mapToValue --> v.set),
      ),
    )

  private def labelSelect(id: String, labelKey: String, placeholderKey: String, v: Var[String],
      disabled: Boolean): HtmlElement =
    val opts = List(
      ("", "contact.selectTopic"),
      ("general", "contact.optGeneral"),
      ("reservation", "contact.optReservation"),
      ("catering", "contact.optCatering"),
      ("feedback", "contact.optFeedback"),
      ("other", "contact.optOther"),
    )
    div(cls := "field",
      label(cls := "field-label", forId := id, child.text <-- LocaleStore.t(labelKey, labelKey)),
      select(id := id, name := id, disabled(disabled),
        controlled(value <-- v.signal, onChange.mapToValue --> v.set),
        opts.map { case (value, key) =>
          option(value := value, child.text <-- LocaleStore.t(key, key))
        },
      ),
    )

  private def labelTextarea(id: String, labelKey: String, placeholderKey: String, v: Var[String],
      disabled: Boolean): HtmlElement =
    div(cls := "field",
      label(cls := "field-label", forId := id, child.text <-- LocaleStore.t(labelKey, labelKey)),
      textarea(id := id, name := id, rows := 4, disabled(disabled),
        placeholder := LocaleStore.t(placeholderKey, placeholderKey).now(),
        controlled(value <-- v.signal, onInput.mapToValue --> v.set),
      ),
    )
end ContactPage
