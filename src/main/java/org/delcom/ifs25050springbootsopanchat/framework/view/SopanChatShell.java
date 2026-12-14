package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Inline;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.TargetElement;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.aura.Aura;

import java.util.Map;

@StyleSheet(Aura.STYLESHEET)
@Meta(
        name = "description",
        content = "Kelola izin mahasiswa IT Del dan susun draf pesan WhatsApp formal untuk asrama, dosen, dan BAAK dengan SopanChat."
)
public class SopanChatShell implements AppShellConfigurator {

    @Override
    public void configurePage(AppShellSettings settings) {

        settings.addLink(
                Inline.Position.PREPEND,
                "aura/fonts/InstrumentSans/InstrumentSans.woff2",
                Map.of(
                        "rel", "preload",
                        "as", "font",
                        "type", "font/woff2",
                        "crossorigin", "anonymous"
                )
        );

        settings.addInlineWithContents(
                UiHelper.GLOBAL_CSS + MOBILE,
                Inline.Wrapping.STYLESHEET
        );

        settings.addInlineWithContents(
                TargetElement.BODY,
                Inline.Position.APPEND,
                STATUS,
                Inline.Wrapping.JAVASCRIPT
        );
    }

    private static final String STATUS = """
            (() => {

              document.documentElement.lang = 'id';

              function label(node) {

                if (node.localName !== 'vaadin-connection-indicator') {
                  return;
                }

                node.setAttribute('role', 'region');
                node.setAttribute('aria-label', 'Status koneksi');
                node.setAttribute('aria-live', 'polite');
              }

              document.querySelectorAll(
                'vaadin-connection-indicator'
              ).forEach(label);

              new MutationObserver(records => {

                for (const record of records) {
                  record.addedNodes.forEach(label);
                }

              }).observe(document.body, {
                childList: true
              });

            })();
            """;

    private static final String MOBILE = """
            .sc-auth h1 {
              font-size: 1.55rem;
            }

            @media (max-width: 900px) {

              .sc-auth {
                height: auto !important;
                align-content: start;
                background: #f1f5f9;
              }

              .sc-auth > vaadin-vertical-layout {
                flex-basis: 100% !important;
                height: auto !important;
                min-height: 0 !important;
                padding: 20px !important;
              }

              .sc-auth > :first-child > :not(:first-child) {
                display: none;
              }

              .sc-auth .sc-card {
                padding: 20px !important;
              }

              .sc-tagline,
              .sc-user-name {
                display: none;
              }

              .sc-header {
                padding: 8px !important;
              }
            }

            @media (prefers-reduced-motion: reduce) {

              .sc-pulse-dot {
                animation: none;
              }

              .sc-card,
              .sc-interactive-card,
              .sc-nav-btn,
              .sc-btn-action {
                transition: none;
              }
            }
            """;
}