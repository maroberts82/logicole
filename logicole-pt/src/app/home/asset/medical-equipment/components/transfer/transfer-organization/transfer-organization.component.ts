import {Component, Input, OnInit} from '@angular/core';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'medical-equipment-transfer-organization',
  templateUrl: './transfer-organization.component.html',
  styles: []
})
export class TransferOrganizationComponent implements OnInit {
  @Input() public header: string = '';
  @Input() public organization: OrganizationRef = new OrganizationRef();
  @Input() public customer: OrganizationRef = new OrganizationRef();

  public organizationLabel: string = 'Organization';
  public customerLabel: string = 'Customer';

  constructor() { }

  public ngOnInit() {
  }

}
