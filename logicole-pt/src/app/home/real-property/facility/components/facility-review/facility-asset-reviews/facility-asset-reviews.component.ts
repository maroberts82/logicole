import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityReview} from '../../../../models/facility-review.model';
import {AssetReviewType} from '../../../../models/asset-review-type.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-asset-reviews',
  templateUrl: './facility-asset-reviews.component.html',
  styles: []
})
export class FacilityAssetReviewsComponent implements OnInit {

  public collapsed: boolean = false;
  public editingAssetReviews: boolean = false;

  public assetReviewsToEdit: FacilityReview[] = [];
  public assetReviewTypes: Array<AssetReviewType> = [];
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_REVIEW_ASSET_REVIEWS_EDIT);
  }

  public addAsset() {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    const newReview: FacilityReview = new FacilityReview();
    newReview.facilityRef.name = this.facilityService.selectedFacility.name;
    newReview.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
    newReview.facilityRef.id = this.facilityService.selectedFacility.id;
    newReview.facilityRef.siteDodaac =
      this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;
    newReview.isReadOnly = false;
    this.assetReviewsToEdit.push(newReview);
  }

  public cancelEditAssetReviews() {
    this.setEditing(false);
    this.assetReviewsToEdit = [];
  }

  private checkDuplicateAssetReview(index, facilityReviewId = null, reviewDate, assetReviewTypeRefId): boolean {
    let isDuplicate = false;
    let chkCount: number = 0;
    const dateReviewDate = new Date(reviewDate);
    const strReviewDate: string = (dateReviewDate.getMonth() + 1) + '/' + dateReviewDate.getDate() + '/' + dateReviewDate.getFullYear();

    for (const facilityAssetReview of this.assetReviewsToEdit) {
      if (!facilityAssetReview.isMarkedForDelete && chkCount !== index &&
        !this.utilService.isNullOrEmpty(facilityAssetReview.reviewDate) && !this.utilService.isNullOrEmpty(facilityAssetReview.assetReviewTypeRef.id)) {
        const dateAssetReviewReviewDate = new Date(facilityAssetReview.reviewDate);
        const strAssetReviewReviewDate: string = (dateAssetReviewReviewDate.getMonth() + 1) + '/' + dateAssetReviewReviewDate.getDate() + '/' + dateAssetReviewReviewDate.getFullYear();


        if (!this.utilService.isNullOrEmpty(facilityReviewId)) {
          // Check duplicates for updating existing Facility Review
          if (facilityReviewId !== facilityAssetReview.id && (strReviewDate === strAssetReviewReviewDate && facilityAssetReview.assetReviewTypeRef.id === assetReviewTypeRefId)) {
            isDuplicate = true;
            break;
          }
        } else {
          // Check duplicates for adding new Facility Review
          if (strReviewDate === strAssetReviewReviewDate && facilityAssetReview.assetReviewTypeRef.id === assetReviewTypeRefId) {
            isDuplicate = true;
            break;
          }
        }
      }
      chkCount = chkCount + 1;
    }
    return isDuplicate;
  }

  public editAssetReviews() {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityService.getAssetReviewRefs().subscribe(result => {
      this.assetReviewTypes = result;
      this.setEditing(true);
      this.assetReviewsToEdit = this.facilityService.currentFacilityAssetReviews.map(p => Object.assign({}, p));
      for (const assetReview of this.assetReviewsToEdit) {
        assetReview.isReadOnly = true;
      }
    }, error => {
      this.notificationService.errorMsg('Error Retrieving the Review Types');
    });
  }

  public isValid() {
    let isValid = true;
    let utilCount: number = 0;

    for (const facilityAssetReview of this.assetReviewsToEdit) {
      if (facilityAssetReview.isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        if (this.utilService.isNullOrEmpty(facilityAssetReview.reviewDate)) {
          isValid = false;
          this.notificationService.errorMsg('Review/Event Date is required');
          break;
        }
        if (!facilityAssetReview.id && this.utilService.isNullOrEmpty(facilityAssetReview.assetReviewTypeRef.id)) {
          isValid = false;
          this.notificationService.errorMsg('Review Type is required');
          break;
        }
        if (facilityAssetReview.assetReviewTypeRef.code === 'APPR' &&
          this.utilService.isNullOrUndefined(facilityAssetReview.fairMarketValue)) {
          isValid = false;
          this.notificationService.errorMsg('Fair Market Value Amount is required');
          break;
        }
        if (this.checkDuplicateAssetReview(utilCount, facilityAssetReview.id, facilityAssetReview.reviewDate, facilityAssetReview.assetReviewTypeRef.id)) {
          isValid = false;
          this.notificationService.errorMsg('Duplicate Asset Review cannot be saved');
          break;
        }
      }
      utilCount = utilCount + 1;
    }
    return isValid;
  }

  private refreshFacilityServiceFacilityAssetReviews() {
    this.facilityService.getFacilityAssetReview(this.facilityService.selectedFacility.id).subscribe(result => {
      this.facilityService.currentFacilityAssetReviews = [];
      for (let i = 0; i < result.length; i++) {
        this.facilityService.currentFacilityAssetReviews.push(new FacilityReview(result[i]));
      }
    });
  }

  public removeFacilityAssetReview(index: number) {
    if (!this.utilService.isNullOrEmpty(this.assetReviewsToEdit[index])) {
      this.assetReviewsToEdit.splice(index, 1);
    }
  }

  public save() {
    if (this.isValid()) {

      for (let i = 0; i < this.assetReviewsToEdit.length; i++) {
        if (this.assetReviewsToEdit[i].isMarkedForDelete) {
        } else { // record is not marked for delete
          // process any newly added facilityAssetReviews
          if ( this.utilService.isNullOrEmpty(this.assetReviewsToEdit[i].id)) {

            // fill in facilityRef fields with valid values
            this.assetReviewsToEdit[i].facilityRef.id = this.facilityService.selectedFacility.id;
            this.assetReviewsToEdit[i].facilityRef.name = this.facilityService.selectedFacility.name;
            this.assetReviewsToEdit[i].facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.assetReviewsToEdit[i].facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;
          }
        }
      }

      if (this.assetReviewsToEdit.length > 0) {
        this.updateFacilityAssetReviews(this.assetReviewsToEdit);
      }

      this.notificationService.successMsg('Facility Asset Reviews saved');
      this.setEditing(false);
    }
  }

  public setAssetReviewType(facilityReviewIndex, assetReviewTypeRefId: string) {
    for (const type of this.assetReviewTypes) {
      if (type.id === assetReviewTypeRefId) {
        this.assetReviewsToEdit[facilityReviewIndex].assetReviewTypeRef = Object.assign({}, type);

        // Reset fair market value if review type is not APPR
        if (type.code !== 'APPR') {
          this.assetReviewsToEdit[facilityReviewIndex].fairMarketValue = null;
        }
        break;
      }
    }
  }

  public updateFacilityAssetReviews(facilityAssetReviews: FacilityReview[]) {

    for (let i = 0; i < this.assetReviewsToEdit.length; i++) {
      delete facilityAssetReviews[i].isReadOnly;
    }

    this.facilityService.updateFacilityAssetReviews(facilityAssetReviews).subscribe(updatedFacilityAssetReview => {
      this.refreshFacilityServiceFacilityAssetReviews();
    });
  }

  private setEditing(isEditing: boolean): void {
    this.editingAssetReviews = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
