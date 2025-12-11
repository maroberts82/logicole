import {Directive, EventEmitter, Input} from '@angular/core';

@Directive({
  selector: '[lcWorkOrderDomain]'
})
export class WorkOrderDomainDirective {
  public domain: string;
  public change: EventEmitter<string> = new EventEmitter<string>();

  constructor() {
  }

  @Input() set lcWorkOrderDomain(domain: string) {
    if (this.domain !== domain) {
      this.domain = domain;
      this.change.emit(this.domain);
    }
  }
}
