/**
 * Клас для форматування дати на український формат
 * (хх.хх.хххх хх:хх)
 */
class DateFormatter {
  static formatDate(date) {
    if (!date) return "—";

    const parsedDate = new Date(date);

    if (Number.isNaN(parsedDate.getTime())) return "—";

    return new Intl.DateTimeFormat("uk-UA", {
      timeZone: "Europe/Kyiv",
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
      hourCycle: "h23",
    })
      .format(parsedDate)
      .replace(",", "");
  }
}

export default DateFormatter;
