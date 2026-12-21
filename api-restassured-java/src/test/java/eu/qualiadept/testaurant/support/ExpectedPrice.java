package eu.qualiadept.testaurant.support;

import eu.qualiadept.testaurant.model.CartItem;
import eu.qualiadept.testaurant.model.MenuItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * An independent calculation of what a cart should cost, from the menu prices and VAT rates.
 * Prices in the menu exclude VAT. Delivery costs a flat fee (observed, not in the API spec).
 */
public record ExpectedPrice(BigDecimal subtotal, BigDecimal vat, BigDecimal deliveryFee, BigDecimal grandTotal) {

    public static final BigDecimal DELIVERY_FEE = new BigDecimal("12.00");

    public static ExpectedPrice of(List<MenuItem> menu, List<CartItem> cart, boolean delivery) {
        Map<Integer, MenuItem> byId = menu.stream().collect(Collectors.toMap(MenuItem::id, Function.identity()));
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (CartItem line : cart) {
            MenuItem item = byId.get(line.id());
            if (item == null) {
                throw new IllegalArgumentException("No menu item with id " + line.id());
            }
            BigDecimal lineTotal = item.price().multiply(BigDecimal.valueOf(line.qty()));
            subtotal = subtotal.add(lineTotal);
            vat = vat.add(lineTotal.multiply(item.vatRate()).movePointLeft(2));
        }
        BigDecimal fee = delivery ? DELIVERY_FEE : BigDecimal.ZERO;
        vat = vat.setScale(2, RoundingMode.HALF_UP);
        return new ExpectedPrice(subtotal, vat, fee, subtotal.add(vat).add(fee));
    }
}
