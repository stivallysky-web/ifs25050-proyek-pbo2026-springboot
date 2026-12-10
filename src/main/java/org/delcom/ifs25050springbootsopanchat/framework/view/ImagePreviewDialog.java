package org.delcom.ifs25050springbootsopanchat.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class ImagePreviewDialog extends Dialog {
    private static final String STYLE_CURSOR = "cursor";
    private static final String CURSOR_ZOOM_IN = "zoom-in";
    private boolean zoomed = false;

    public ImagePreviewDialog(String imageUrl, String altText) {
        setHeaderTitle("Pratinjau Lampiran");
        setWidth("760px");
        setMaxWidth("95vw");

        Image image = new Image(imageUrl, altText);
        image.getStyle()
                .set("max-width", "100%")
                .set("max-height", "65vh")
                .set("transition", "transform 0.2s ease")
                .set("transform-origin", "center center")
                .set(STYLE_CURSOR, CURSOR_ZOOM_IN);

        Div container = new Div(image);
        container.getStyle()
                .set("overflow", "auto")
                .set("text-align", "center")
                .set("padding", "12px");

        Button zoomBtn = new Button("Zoom 1.8x");
        zoomBtn.addClickListener(e -> {
            zoomed = !zoomed;
            if (zoomed) {
                image.getStyle().set("transform", "scale(1.8)").set(STYLE_CURSOR, "zoom-out");
                zoomBtn.setText("Reset 1.0x");
            } else {
                image.getStyle().set("transform", "scale(1.0)").set(STYLE_CURSOR, CURSOR_ZOOM_IN);
                zoomBtn.setText("Zoom 1.8x");
            }
        });

        Button closeBtn = new Button("Tutup", e -> close());
        add(container);
        getFooter().add(new HorizontalLayout(zoomBtn, closeBtn));
    }
}