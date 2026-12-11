export default class MeasureMapper {
  static from(measures) {
    return measures.map((measure) => ({
      id: measure.id,
      measureName: measure.measureName,
      measureSymbol: measure.measureSymbol,
    }));
  }
}
