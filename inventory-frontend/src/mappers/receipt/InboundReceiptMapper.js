import DateFormatter from "../../util/DateFormatter";

/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class InboundReceiptMapper {
  static toTableRows(receipts) {
    return receipts.map((receipt) => [
      receipt.id,
      receipt.title,
      receipt.currentStatus,
      DateFormatter.formatDateTime(receipt.deliveredAt),
      receipt.totalSumWithoutVat,
      receipt.totalSumWithVat,
    ]);
  }

  static toViewData(data) {
    return {
      id: data.id,
      title: data.title,
      currentStatus: data.currentStatus,
      createdAt: DateFormatter.formatDateTime(data.createdAt),
      createdBy: data.createdByEmail,
      updatedAt: DateFormatter.formatDateTime(data.updatedAt),
      updatedBy: data.updatedByEmail,
      counterparty: data.counterpartyEmail,
      deliveredAt: DateFormatter.formatDateTime(data.deliveredAt),
      totalSumWithoutVat: data.totalSumWithoutVat,
      totalSumWithVat: data.totalSumWithVat,
    };
  }

  static toFormData(receipt = {}) {
    return {
      title: receipt.title ?? "",
      counterpartyId: String(
        receipt.counterpartyId ?? receipt.counterparty?.id ?? "",
      ),
      deliveredAt: receipt.deliveredAt ?? "",
      currentStatus: receipt.currentStatus ?? ""
    };
  }

  static toCreateRequest(data) {
    return {
      title: data.title,
      counterpartyId: Number(data.counterpartyId),
      deliveredAt: data.deliveredAt
        ? new Date(data.deliveredAt).toISOString()
        : null,
    };
  }

  static toEditRequest(data) {
    return this.toCreateRequest(data);
  }
}
