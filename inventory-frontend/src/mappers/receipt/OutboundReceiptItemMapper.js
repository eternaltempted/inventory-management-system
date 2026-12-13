
/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class OutboundReceiptItemMapper {
  static toFormData(data = {}) {
    return {
      batchId: data.batchId ?? "",
      qty: data.qty ?? "",
      vatPercentage: data.vatPercentage ?? "",
    };
  }

  static toCreateRequest(data, outboundDeliveryId) {
    return {
      outboundDeliveryId: Number(outboundDeliveryId),
      batchId: Number(data.batchId),
      qty: Number(data.qty),
      vatPercentage: Number(data.vatPercentage),
    };
  }
}
