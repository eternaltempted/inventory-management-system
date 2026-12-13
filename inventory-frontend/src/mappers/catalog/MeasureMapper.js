/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class MeasureMapper {
  static from(measures) {
    return measures.map((measure) => ({
      id: measure.id,
      measureName: measure.measureName,
      measureSymbol: measure.measureSymbol,
    }));
  }

  static toTableRows(measureData) {
    return measureData.map((measure) => [
      measure.id,
      measure.measureName,
      measure.measureSymbol
    ]);
  }

  static toFormData(measure = {}) {
    return {
      measureName: measure.measureName,
      measureSymbol: measure.measureSymbol,
    };
  }

  static toCreateRequest(data) {
    return {
      measureName: data.measureName,
      measureSymbol: data.measureSymbol,
    };
  }

  static toEditRequest(data) {
    return {
      measureName: data.measureName,
      measureSymbol: data.measureSymbol,
    };
  }

  static toViewRequest(data) {
    return {
      id: data.id,
      measureName: data.measureName,
      measureSymbol: data.measureSymbol,
    };
  }
}
