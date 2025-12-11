import {Directive, Input, OnDestroy, OnInit, TemplateRef, ViewContainerRef} from '@angular/core';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrderDomainElementService} from '../services/work-order-domain-element.service';
import {WorkOrderDomainDirective} from './work-order-domain.directive';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrderDomainElementConfiguration} from '../constants/work-order-domain-element.constants';

@Directive({
  selector: '[lcWorkOrderDomainElement]'
})
export class WorkOrderDomainElementDirective implements OnInit, OnDestroy {
  private element: string;
  private isAllowedElementAccess: boolean;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private viewContainer: ViewContainerRef,
              private permissionService: PermissionService,
              private workOrderDomainElementService: WorkOrderDomainElementService,
              private templateRef: TemplateRef<any>,
              private workOrderDomainDirective: WorkOrderDomainDirective) {
  }

  public ngOnInit() {
    this.load();
    this.workOrderDomainDirective.change.pipe(takeUntil(this.destroy$)).subscribe(() => this.load());
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private load(): void {
    this.isAllowedElementAccess = true; // TODO - this.permissionService.checkElements(this.element);
    this.viewContainer.clear();

    if (this.isAllowedElementAccess
      && this.workOrderDomainElementService.isElementAvailableForDomain(this.element, this.workOrderDomainDirective.domain)) {
      this.viewContainer.createEmbeddedView(this.templateRef, {'configuration': this.loadConfiguration()});
    }
  }

  private loadConfiguration(): WorkOrderDomainElementConfiguration {
    return this.workOrderDomainElementService.getDomainElementConfiguration(this.workOrderDomainDirective.domain, this.element);
  }

  @Input()
  set lcWorkOrderDomainElement(element: string) {
    this.element = element;
  }
}
