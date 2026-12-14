package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25050springbootsopanchat.framework.auth.AuthSession;

import java.util.Locale;

public abstract class AbstractAdminView extends VerticalLayout implements BeforeEnterObserver {
protected final AuthSession authSession;
protected final TextField searchField = new TextField();

protected AbstractAdminView(AuthSession authSession, String maxWidth) {
    this.authSession = authSession;
    setWidthFull();
    setPadding(true);
    setSpacing(true);
    addClassName("sc-page-enter");
    getElement().setAttribute("role", "main");
    getStyle().set("max-width", maxWidth).set(UiHelper.CSS_MARGIN, "0 auto");
}

@Override
public void beforeEnter(BeforeEnterEvent event) {
    if (!authSession.isLoggedIn()) {
        event.forwardTo(LoginView.class);
        return;
    }
    if (!authSession.isAdmin()) {
        event.forwardTo(DashboardView.class);
        return;
    }
    renderPage();
}

protected abstract void renderPage();

protected HorizontalLayout buildAdminHeader(String headingText, String subtitleText, String badgeText) {
    H2 title = new H2(headingText);
    title.getStyle().set(UiHelper.CSS_MARGIN, "0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_DARK);
    Paragraph sub = new Paragraph(subtitleText);
    sub.getStyle().set(UiHelper.CSS_MARGIN, "4px 0 0 0").set(UiHelper.CSS_COLOR, UiHelper.COLOR_MUTED).set(UiHelper.CSS_FONT_SIZE, "0.88rem");
    VerticalLayout titleBox = new VerticalLayout(title, sub);
    titleBox.setPadding(false);
    titleBox.setSpacing(false);

    Span badge = UiHelper.createPill(badgeText, "#fce7f3", "#be185d");
    HorizontalLayout header = new HorizontalLayout(titleBox, badge);
    header.setWidthFull();
    header.expand(titleBox);
    header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
    return header;
}

protected void configureSearchField(String placeholder, Runnable onSearch) {
    searchField.setPlaceholder(placeholder);
    searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
    searchField.setClearButtonVisible(true);
    searchField.setValueChangeMode(ValueChangeMode.EAGER);
    searchField.addValueChangeListener(e -> onSearch.run());
}

protected String currentQuery() {
    return searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
}

protected static boolean matchesQuery(String value, String query) {
    return value != null && value.toLowerCase(Locale.ROOT).contains(query);
}
}