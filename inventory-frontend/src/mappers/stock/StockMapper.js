import DateFormatter from "../../util/DateFormatter";

/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class StockMapper {
  static toTableRows(data) {
    return data.map((stock) => [
      stock.batchId,
      stock.productId,
      stock.productSku,
      stock.productName,
      stock.batchNumber,
      DateFormatter.formatDate(stock.expiryDate),
      stock.qty,
      stock.unitPrice
    ]);
  }

  static toViewData(data) {
    return {
      id: data.id,
      productId: data.productId,
      productSku: data.productSku,
      productName: data.productName,
      batchNumber: data.batchNumber,
      expiryDate: DateFormatter.formatDate(data.expiryDate),
      qty: data.qty,
      unitPrice: data.unitPrice
    };
  }
}
