import {Component, OnDestroy, OnInit} from '@angular/core';

import {Assemblage} from '../../models/assemblage.model';
import {Transition} from '@uirouter/core';
import {AssemblageService} from '../../services/assemblage.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {Subject} from 'rxjs';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {AuthoritativeAssemblageRef} from '../../models/authoritative-assemblage-ref.model';
import {UtilService} from '../../../../services/util.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssociatedOrganizationRef} from '../../models/associated-organization-ref.model';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-authoritative-assemblage-details',
  templateUrl: './authoritative-assemblage-details.component.html',
})
export class AuthoritativeAssemblageDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  private transitionParams: any;
  public authoritativeAssemblage: AuthoritativeAssemblage;

  constructor(public assemblageService: AssemblageService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService) {
  }

  public ngOnInit() {
    this.transitionParams = this.transition.params();
    if (this.transitionParams.assemblage) {
      this.authoritativeAssemblage = new AuthoritativeAssemblage(this.transitionParams.assemblage);
    }
  }

  public goBack() {
    this.navigationService.navigateTo(RouteAssemblageConstants.AUTHORITATIVE_ASSEMBLAGES);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAssemblage(authoritativeAssemblage: AuthoritativeAssemblage) {
    this.assemblageService.selectedAssemblage = new Assemblage();
    this.assemblageService.selectedAssemblage.identifier = authoritativeAssemblage.identifier;
    this.assemblageService.selectedAssemblage.increment = authoritativeAssemblage.increment;
    this.assemblageService.selectedAssemblage.description = authoritativeAssemblage.description;
    this.assemblageService.selectedAssemblage.stockNumber = authoritativeAssemblage.stockNumber;
    this.assemblageService.selectedAssemblage.subAssemblage = authoritativeAssemblage.subAssemblage;
    this.assemblageService.selectedAssemblage.publishedDate = authoritativeAssemblage.publishedDate;
    this.assemblageService.selectedAssemblage.updateDate = authoritativeAssemblage.updateDate;
    this.assemblageService.selectedAssemblage.authoritativeAssemblageRef = new AuthoritativeAssemblageRef(authoritativeAssemblage.id);
    this.assemblageService.selectedAssemblage.type = 'Standard';
    this.assemblageService.selectedAssemblage.operationalStatus = 'Mobility';
    this.assemblageService.selectedAssemblage.scope = 'LOG Owned';
    this.assemblageService.selectedAssemblage.allowanceStandardManager = authoritativeAssemblage.allowanceStandardManager;
    this.assemblageService.selectedAssemblage.unitTypeCode = authoritativeAssemblage.unitTypeCode;
    this.assemblageService.selectedAssemblage.pilotUnitOrganizationRef = authoritativeAssemblage.pilotUnitOrganizationRef;
    this.assemblageService.selectedAssemblage.pilotUnitOrganizationRef =
      this.authoritativeAssemblageStagingService.mapPilotUnitDisplayText(this.assemblageService.selectedAssemblage.pilotUnitOrganizationRef);
    this.assemblageService.selectedAssemblage.levelOfCare = authoritativeAssemblage.levelOfCare;
    this.assemblageService.selectedAssemblage.manpowerAndEquipmentForcePackaging = authoritativeAssemblage.manpowerAndEquipmentForcePackaging;
    this.assemblageLookupApiService.getAssociatedOrganizationRefByCode(authoritativeAssemblage.associatedOrganization)
      .pipe(takeUntil(this.destroy$))
      .subscribe((associatedOrganizationRef: AssociatedOrganizationRef) => {
        if (associatedOrganizationRef) {
          this.assemblageService.selectedAssemblage.associatedOrganizationRef.id = associatedOrganizationRef.id;
          this.assemblageService.selectedAssemblage.associatedOrganizationRef.code = associatedOrganizationRef.code;
          this.assemblageService.selectedAssemblage.associatedOrganizationRef.name = associatedOrganizationRef.name;
          this.assemblageService.selectedAssemblage.associatedOrganizationRef = this.mapAssociatedOrganizationDisplayText(this.assemblageService.selectedAssemblage.associatedOrganizationRef);
        }
        this.navigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGES_NEW);
      });
  }

  private mapAssociatedOrganizationDisplayText(ref: AssociatedOrganizationRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.name}`
    };
  }
}
