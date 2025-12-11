import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {Observable, of} from 'rxjs';
import {OrganizationRef} from '@lc-app-models';
import {delay, finalize} from 'rxjs/operators';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {LoggerService} from '@lc-logger-service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'medical-equipment-transfer-to',
  templateUrl: './transfer-to.component.html',
  styles: []
})
export class TransferToComponent implements OnInit {
  @Input() public toOrganizationInit: OrganizationRef;
  @Input() public toCustomerInit: OrganizationRef;

  @ViewChild('transferToForm')
  public transferToForm: NgForm;

  public toOrganization: OrganizationRef;
  public toCustomer: OrganizationRef;

  public organizationOptions$: Observable<Array<OrganizationRef>> = of([]);
  public customerOptions$: Observable<Array<OrganizationRef>> = of([]);

  public loadingOrganizations: boolean = false;
  public loadingCustomers: boolean = false;

  constructor(private medicalEquipmentService: MedicalEquipmentService,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.organizationOptions$ = this.getOrganizationOptions();
    this.toOrganization = this.toOrganizationInit || null;
    this.toCustomer = this.toCustomerInit || null;
  }

  private getOrganizationOptions(): Observable<Array<OrganizationRef>> {
    this.loadingOrganizations = true;
    return this.medicalEquipmentService.getOrganizationRefsByCurrentUserScope().pipe(
      delay(0),
      finalize(() => this.loadingOrganizations = false)
    );
  }

  private getCustomerOptions(organizationId: string): Observable<Array<OrganizationRef>> {
    this.loadingCustomers = true;
    return this.medicalEquipmentService.getChildOrganizationRefsById(organizationId).pipe(
      delay(0),
      finalize(() => this.loadingCustomers = false)
    );
  }

  public onOrganizationChange(organization: OrganizationRef|null): void {
    if (organization) {
      this.customerOptions$ = this.getCustomerOptions(organization.id);
    } else {
      this.toCustomer = null;
    }
  }

}
