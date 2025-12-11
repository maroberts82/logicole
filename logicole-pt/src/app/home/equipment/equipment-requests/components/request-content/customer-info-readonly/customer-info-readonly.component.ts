import {Component} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {Customer, Organization, OrganizationRef, Person} from '@lc-app-models';

@Component({
  selector: 'lc-customer-info-readonly',
  templateUrl: './customer-info-readonly.component.html'
})
export class CustomerInfoReadonlyComponent {

  constructor(public requestService: RequestService) {
  }

  public getRequestRequester(): Person {
    return this.requestService.request.requestInformation.requestor || new Person();
  }

  public getRequestOrganization(): OrganizationRef {
    return this.requestService.request.requestInformation.submitter.nodeRef || new OrganizationRef();
  }

  public getRequestCustomer(): Customer {
    return this.requestService.request.requestInformation.customer || new Customer();
  }
}
