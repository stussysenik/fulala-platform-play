// ============================================================================
// LanguageToggle — cycles en/cs/zh/de. Compact pill group.
// ============================================================================
package fulala.client.components

import com.raquo.laminar.api.L.*
import com.raquo.laminar.api.features.unitArrows
import fulala.client.state.LocaleStore

object LanguageToggle:
  private val codes = List("en", "cs", "zh", "de")
  def apply(): HtmlElement =
    div(
      display := "flex", gap := "0.25rem",
      children <-- LocaleStore.locale.signal.map { current =>
        codes.map { c =>
          val active = c == current
          button(
            c,
            cls := "lang-pill",
            if active then backgroundColor := "var(--color-accent)" else backgroundColor := "transparent",
            if active then color := "#fff" else color := "var(--color-text-muted)",
            if active then borderColor := "var(--color-accent)" else borderColor := "var(--color-border)",
            onClick.preventDefault --> { LocaleStore.setLocale(c) },
          )
        }
      },
    )
end LanguageToggle
