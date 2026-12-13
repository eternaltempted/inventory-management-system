/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class InboundReceiptItemMapper {
  static toFormData(data = {}) {
    return {
      productId: data.productId ?? "",
      batchNumber: data.batchNumber ?? "",
      expiryDate: data.expiryDate ?? "",
      qtyAccepted: data.qtyAccepted ?? "",
      qtyDelivered: data.qtyDelivered ?? "",
      reasonOfDeviation: data.reasonOfDeviation ?? "",
      vatPercentage: data.vatPercentage ?? "",
    };
  }

  static toCreateRequest(data) {
    return {
      productId: Number(data.productId),
      batchNumber: data.batchNumber,
      expiryDate: data.expiryDate || null,
      qtyAccepted: Number(data.qtyAccepted),
      qtyDelivered: Number(data.qtyDelivered),
      reasonOfDeviation: data.reasonOfDeviation || null,
      vatPercentage: Number(data.vatPercentage),
    };
  }
}
