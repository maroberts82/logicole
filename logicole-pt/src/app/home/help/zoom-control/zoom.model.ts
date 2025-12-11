export class Zoom {

  private minScale: number = 0.1;
  private maxScale: number = 2.0;
  private useLog: boolean = true;

  constructor() {
  }

  public setMinMaxScale(min: number, max: number) {
    this.minScale = min;
    this.maxScale = max;
  }

  public getScale(val: number) {
    if (this.useLog) {
      return Math.pow(Math.E, ((val / 100) * Math.log(this.maxScale / this.minScale) + Math.log(this.minScale)));
    } else {
      return this.minScale + val * val * val * 0.000002;
    }
  }

  public getScalePercent(val: number) {
    if (val < this.minScale) {
      return 0;
    }
    if (this.useLog) {
      return 100 * Math.log(val / this.minScale) / Math.log(this.maxScale / this.minScale);
    } else {
      return (val > this.minScale) ? Math.pow(((val - this.minScale) / 0.000002), 1 / 3) : 0;
    }
  }

}
