import {Component} from '@angular/core';

@Component({
  selector: 'lc-zoom-control',
  templateUrl: './zoom-control.component.html',
  styleUrls: ['./zoom-control.component.scss']
})
export class ZoomControlComponent {

  public zoom: number = 0;
  public sliderValue: number = 0;
  public sliderHidden: boolean = true;

  constructor() {
  }

  public zoomClicked() {
    this.sliderHidden = !this.sliderHidden;
  }

  public hideSlider() {
    this.sliderHidden = true;
  }

  public mouseExitedSlider() {
    this.hideSlider();
  }

  public sliderInput(val: string) {
    // val ranges from 0 to 100.  Convert to appropriate scale:
    this.sliderValue = Number(val);
    this.zoom = this.sliderValue;
  }

  public setSliderValue(val: number) {
    this.sliderValue = val;
  }
}
