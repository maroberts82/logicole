import {AfterContentChecked, Component, Input} from '@angular/core';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';

@Component({
  selector: 'lc-package-unit-description',
  templateUrl: './package-unit-description.component.html'
})
export class PackageUnitDescriptionComponent implements AfterContentChecked {

  @Input()
  public packageUnitDescriptionId: string;
  @Input()
  public packaging: any;
  @Input()
  public packagingList;
  @Input()
  public quantity;
  @Input()
  public text;
  public suggestedPackageUnitDescrText: string;

  constructor(private abiUtilityService: AbiUtilityApiService) {
  }

  public ngAfterContentChecked(): void {
    this.updateSuggestedPackageUnitDescrText();
  }

  public onApplySuggestedTextClicked(): void {
    this.updateSuggestedPackageUnitDescrText();
    this.packaging.packageUnitDescription = this.suggestedPackageUnitDescrText;
  }

  public updateSuggestedPackageUnitDescrText() {
    this.suggestedPackageUnitDescrText = this.abiUtilityService.buildPackageUnitDescriptionSuggestedText(this.packagingList,
      this.quantity, this.text, this.packaging.innerPackMultiple, this.packaging.packageUnitText,
      this.packaging.packageQuantity);
  }

}
