import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {FeatureFlag, FeatureFlagRef} from '@lc-app-models';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';

@Component({
  selector: 'lc-feature-flag-selector',
  templateUrl: './feature-flag-selector.component.html'
})
export class FeatureFlagSelectorComponent implements OnInit {

  @Output()
  private removeClicked = new EventEmitter();

  @Output()
  private addClicked = new EventEmitter();

  @Input()
  public displayText: string;

  @Input()
  public featureFlag: FeatureFlag;

  @Input()
  public featureFlagRef: FeatureFlagRef;

  @Input()
  public featureFlagList: FeatureFlag[];

  @Input()
  public name: string;

  constructor(public systemFeatureFlagService: SystemFeatureFlagService) { }

  public ngOnInit() {
  }

  public addFeatureFlag() {
    this.addClicked.emit(this.systemFeatureFlagService.selectedFeatureFlag);
  }

  public removeFeatureFlag() {
    this.removeClicked.emit(this.systemFeatureFlagService.selectedFeatureFlag);
  }

}
