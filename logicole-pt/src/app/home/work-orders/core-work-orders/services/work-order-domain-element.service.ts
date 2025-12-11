import {Injectable} from '@angular/core';
import {
  WorkOrderDomainElementConfiguration,
  WorkOrderDomainElementConstants
} from '../constants/work-order-domain-element.constants';
import {WorkOrderDomain} from '../../models/work-order-domain.enum';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderDomainElementService {
  private domainElements: Map<string, string[]>;

  constructor() {
    this.loadConfiguration();
  }

  private loadConfiguration() {
    this.domainElements = new Map<string, string[]>();

    for (const domain of Object.keys(WorkOrderDomainElementConstants.CONFIGURATION)) {
      this.loadDomainConfiguration(domain, WorkOrderDomainElementConstants.CONFIGURATION[domain]);
    }
  }

  private loadDomainConfiguration(domain: string, domainConfiguration: string[]) {
    for (const element of domainConfiguration) {
      this.loadDomainElementConfiguration(domain, element);
    }
  }

  private loadDomainElementConfiguration(domain: string, element: string) {
    if (!this.domainElements.has(domain)) {
      this.domainElements.set(domain, []);
    }

    this.domainElements.get(domain).push(element);

    if (WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION[domain]
      && WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION[element]) {

    }
  }

  public isElementAvailableForDomain(element: string, domain: string) {
    return this.domainElements.has(domain) && this.domainElements.get(domain).indexOf(element) >= 0;
  }

  public getDomainElementConfiguration(domain: string, element: string): WorkOrderDomainElementConfiguration {
    let configuration: WorkOrderDomainElementConfiguration = new WorkOrderDomainElementConfiguration();

    if (this.isDomainElementConfigurationAvailable(domain, element)) {
      configuration = WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION.get(domain).get(element);
    } else if (this.isDomainElementConfigurationAvailable(WorkOrderDomain.CORE, element)) {
      configuration = WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION.get(WorkOrderDomain.CORE).get(element);
    }

    return configuration;
  }

  private isDomainElementConfigurationAvailable(domain: string, element: string): boolean {
    return WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION.has(domain)
      && WorkOrderDomainElementConstants.ELEMENT_DOMAIN_CONFIGURATION.get(domain).has(element);
  }
}
