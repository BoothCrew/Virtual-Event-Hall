package park.food;

/** フォームから受け取った値(未検証)。 */
public record ApplicationForm(
        String storeName,
        String menuType,
        String representativeName,
        String contact,
        String plannedAt,
        String description,
        String storeColor,
        boolean agreed,
        String website) {
}
