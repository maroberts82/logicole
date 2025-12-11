import {Component, Input, OnInit} from '@angular/core';
import {EngagementModelDefinition} from '../../../../../models/business-service-definition/engagement-model-definition.model';

@Component({
  selector: 'lc-engagement-model-definitions',
  templateUrl: './engagement-model-definitions.component.html',
  styles: []
})
export class EngagementModelDefinitionsComponent implements OnInit {

  private _engagementModelDefinitions: Array<EngagementModelDefinition>;

  public get engagementModelDefinitions(): Array<EngagementModelDefinition> {
    return this._engagementModelDefinitions;
  }

  @Input()
  public set engagementModelDefinitions(value: Array<EngagementModelDefinition>) {
    this._engagementModelDefinitions = value;
  }


  constructor() { }

  public ngOnInit() {

  }



}
