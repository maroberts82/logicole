import {Component, ElementRef, Input, ViewChild} from '@angular/core';
import {Crosswalk} from '../models/crosswalk.model';
import {XwFeature} from '../models/xw-feature.model';
import {XwImage} from '../models/xw-image.model';
import {CrosswalkService} from '../crosswalk.service';

@Component({
  selector: 'lc-xw-feature-detail',
  templateUrl: './xw-feature-detail.component.html',
  styleUrls: ['./xw-feature-detail.component.scss']
})
export class XwFeatureDetailComponent {

  public xwFeature: XwFeature;
  @Input() public crosswalk: Crosswalk;
  @Input() public currentXwImage: XwImage;

  @ViewChild('featureNameElem') private featureNameElem: ElementRef;

  constructor(public crosswalkService: CrosswalkService) { }

  @Input()
  public set currentXwFeature(xwFeature: XwFeature) {
    this.xwFeature = xwFeature;
    if (this.featureNameElem) {
      this.featureNameElem.nativeElement.focus();
    }
  }

}
