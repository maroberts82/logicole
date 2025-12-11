import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-packaging-readonly',
  templateUrl: './packaging-readonly.component.html'
})
export class PackagingReadonlyComponent {

  @Input()
  public spPackagingModel: any;
  @Input()
  public spPackagingDescriptionModel: string;
  @Input()
  public spNetContentTextModel: string;
  @Input()
  public spNetContentQuantityModel: number;

  constructor() {
  }

}
