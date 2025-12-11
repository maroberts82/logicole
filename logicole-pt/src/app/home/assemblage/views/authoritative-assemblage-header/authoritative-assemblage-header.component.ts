import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';

@Component({
  selector: 'lc-authoritative-assemblage-header',
  templateUrl: './authoritative-assemblage-header.component.html'
})
export class AuthoritativeAssemblageHeaderComponent implements OnInit, OnDestroy {

  @ViewChild('authoritativeAssemblageHeaderForm') public authoritativeAssemblageHeaderForm: NgForm;
  @Input() public authoritativeAssemblage: AuthoritativeAssemblage;
  @Input() public isNew: boolean = false;

  public searchOptionsCollapsed: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService) {}

  public ngOnInit() {
    if (this.isNew) {
      this.authoritativeAssemblageStagingService.loadAssociatedOrganizationData();
      this.authoritativeAssemblageStagingService.loadPilotUnits();
      this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef =
        this.authoritativeAssemblageStagingService.mapPilotUnitDisplayText(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
