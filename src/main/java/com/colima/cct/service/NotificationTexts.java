package com.colima.cct.service;

import com.colima.cct.model.OrderEvent;

import java.util.Locale;
import java.util.Map;

// Screen texts of each event, in Spanish
final class NotificationTexts {

    private static final Map<String, String> REJECTIONS = Map.of(
            "INSUFFICIENT_STOCK", "no hay stock suficiente",
            "BELOW_MIN_QUANTITY", "una cantidad está por debajo del mínimo del producto",
            "REPEATED_PRODUCT", "tiene un producto repetido",
            "PRODUCT_UNAVAILABLE", "un producto no está disponible en tu sede",
            "PIM_UNAVAILABLE", "no se pudo reservar el stock");

    record Text(String title, String message) {
    }

    private NotificationTexts() {
    }

    static Text of(OrderEvent event) {
        String order = "La orden " + event.orderId();
        return switch (event.type()) {
            case ORDER_CREATED -> new Text("Orden por pagar",
                    order + " por " + amount(event) + " está lista para pagar.");
            case ORDER_CONFIRMED -> new Text("Pago confirmado",
                    order + " por " + amount(event) + " fue pagada.");
            case ORDER_CANCELLED -> "EXPIRED".equals(event.reason())
                    ? new Text("Orden vencida", order + " venció sin pago y se liberó el stock.")
                    : new Text("Orden anulada", order + " fue anulada y se liberó el stock.");
            case ORDER_REJECTED -> new Text("Orden rechazada", order + " fue rechazada: "
                    + REJECTIONS.getOrDefault(String.valueOf(event.reason()), "no se pudo procesar") + ".");
        };
    }

    private static String amount(OrderEvent event) {
        String symbol = "PEN".equals(event.currency()) ? "S/" : event.currency();
        return event.total() == null ? symbol : String.format(Locale.US, "%s %,.2f", symbol, event.total());
    }
}
