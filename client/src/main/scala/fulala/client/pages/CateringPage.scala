// ============================================================================
// Catering / B2B — service tiers, how-it-steps, CTA. Faithful port of the
// Nuxt pages/catering.vue.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L._
import fulala.client.state.LocaleStore

object CateringPage:
  private case class Tier(emoji: String, titleKey: String, descKey: String, featuresKey: String)
  private case class Step(num: String, titleKey: String, descKey: String)

  def apply(): HtmlElement =
    val tiers = List(
      Tier("🏢", "catering.tierCorporateTitle", "catering.tierCorporateDesc", "catering.tierCorporateFeatures"),
      Tier("🎉", "catering.tierEventTitle", "catering.tierEventDesc", "catering.tierEventFeatures"),
      Tier("🍱", "catering.tierOfficeTitle", "catering.tierOfficeDesc", "catering.tierOfficeFeatures"),
    )
    val steps = List(
      Step("1", "catering.step1Title", "catering.step1Desc"),
      Step("2", "catering.step2Title", "catering.step2Desc"),
      Step("3", "catering.step3Title", "catering.step3Desc"),
      Step("4", "catering.step4Title", "catering.step4Desc"),
    )

    div(cls := "catering-page",
      // hero
      headerTag(cls := "catering-header",
        p(cls := "catering-eyebrow", child.text <-- LocaleStore.t("catering.eyebrow", "")),
        h1(cls := "catering-title", child.text <-- LocaleStore.t("catering.title", "")),
        p(cls := "catering-sub", child.text <-- LocaleStore.t("catering.subtitle", "")),
      ),

      // tiers
      div(cls := "catering-tiers",
        tiers.map { t =>
          div(cls := "catering-tier",
            span(cls := "catering-tier-emoji", t.emoji),
            h3(cls := "catering-tier-title", child.text <-- LocaleStore.t(t.titleKey, t.titleKey)),
            p(cls := "catering-tier-desc", child.text <-- LocaleStore.t(t.descKey, t.descKey)),
            p(cls := "catering-tier-features", child.text <-- LocaleStore.t(t.featuresKey, t.featuresKey)),
          )
        },
      ),

      // how it works
      div(cls := "catering-how",
        h2(cls := "catering-how-title", child.text <-- LocaleStore.t("catering.howTitle", "")),
        div(cls := "catering-steps",
          steps.map { s =>
            div(cls := "catering-step",
              div(cls := "catering-step-num", s.num),
              h4(cls := "catering-step-title", child.text <-- LocaleStore.t(s.titleKey, s.titleKey)),
              p(cls := "catering-step-desc", child.text <-- LocaleStore.t(s.descKey, s.descKey)),
            )
          },
        ),
      ),

      // CTA
      div(cls := "catering-cta",
        h3(cls := "catering-cta-title", child.text <-- LocaleStore.t("catering.ctaTitle", "")),
        p(cls := "catering-cta-desc", child.text <-- LocaleStore.t("catering.ctaDesc", "")),
        div(cls := "catering-cta-actions",
          a(cls := "btn-primary", href := "mailto:hello@fulala.cz?subject=Catering%20Enquiry",
            child.text <-- LocaleStore.t("catering.ctaEmail", "Request a quote")),
          a(cls := "btn-secondary", href := "#/contact",
            child.text <-- LocaleStore.t("catering.ctaContact", "Contact us")),
        ),
      ),
    )
end CateringPage
