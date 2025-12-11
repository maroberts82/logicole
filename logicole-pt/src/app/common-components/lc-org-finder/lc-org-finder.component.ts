import {Component, ElementRef, EventEmitter, OnDestroy, OnInit, Input, Output, ViewChild} from '@angular/core';
import {OrganizationService} from '../../home/organization/services/organization.service';
import {LoggerService} from '@lc-services/*';
import {Organization} from '@lc-app-models';

@Component({
  selector: 'lc-org-finder',
  templateUrl: './lc-org-finder.component.html'
})
export class LcOrgFinderComponent implements OnInit, OnDestroy {

  @ViewChild('findInput', { static: true })
  public findInputElement: ElementRef;

  @Input() public popoverPlacement: string = 'auto';
  @Input() public expandFindTxt: string;
  @Input() public collapseFindTxt: string;
  @Output()
  public orgFoundEmitter = new EventEmitter<any>();

  public isFindCollapsed: boolean = true;

  private _collapseExpandFindTxt: string;
  public get collapseExpandFindTxt(): string {
    return this._collapseExpandFindTxt;
  }

  constructor(private logger: LoggerService,
              public organizationService: OrganizationService) { }

  public ngOnInit() {
    this._collapseExpandFindTxt = this.expandFindTxt;
  }

  public updateCollapse($event){
    $event.preventDefault();
    this.isFindCollapsed = !this.isFindCollapsed;
    if (this.isFindCollapsed){
      this._collapseExpandFindTxt = this.expandFindTxt;
    } else {
      this.findInputElement.nativeElement.focus();  // todo: not working
      this._collapseExpandFindTxt = this.collapseFindTxt;
    }
  }

  public useOrgFound(org: Organization){
    this.logger.info(`Using org found: ${org.name}`);
    this.orgFoundEmitter.emit(org.id);
  }

  public ngOnDestroy(): void {
    this.organizationService.orgToFindRequired = false;
    this.organizationService.orgToFind = null;
    this.organizationService.orgsFound = [];
  }

}
