import { Component, OnInit } from '@angular/core';
import {AuthoritativeDataService} from '../services/authoritative-data.service';

@Component({
  selector: 'lc-data-manager',
  templateUrl: 'authoritative-data-manager.component.html'
})
export class AuthoritativeDataManagerComponent implements OnInit {

  public data: string = 'Installation';
  public maxFileSize: number;
  public selectedCollection: string;
  // These values can't be changed, thye match up to values in the BT
  public selectionOptions: string[] = ['RpimInstallationFile', 'RpimSiteFile', 'RpimAssetFile',
    'RpimAcquisition', 'RpimAllocation', 'RpimAssetReview', 'RpimConfiguration', 'RpimFacility',
    'RpimAdaCompliance', 'RpimAddressStreetPostDirection', 'RpimAddressStreetType',
    'RpimAssetReviewType', 'RpimCommandClaimant', 'RpimConstructionMaterial', 'RpimEpaRegion',
    'RpimFunctionalCapability', 'RpimGsaRegion', 'RpimHistoricStatus', 'RpimInstallationOperationalStatus',
    'RpimMetroStatisticalArea', 'RpimOrganizationCode', 'RpimReimbursableAgreementSupport',
    'RpimReportingComponent', 'RpimRpaInterestType', 'RpimRpaOperationalStatus',
    'RpimRpaSustainability', 'RpimRpaType', 'RpimSiteOperationalStatus', 'RpimUnitOfMeasureCode'];

  constructor(private authoritativeDataService: AuthoritativeDataService) { }

  public ngOnInit() {
     this.authoritativeDataService.getMaxPostSize().subscribe((result) => {
       this.maxFileSize = result;
     });
  }
}
