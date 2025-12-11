import {Component, ElementRef, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {ViewOrdersService} from '../../view-orders/services/vieworders.service';
import {OrderDTO} from '../../view-orders/models/order-dto.model';
import {OrderItemsRecordForm} from '../../models/order-items-record-form-model';
import {OrderItem} from '../../view-orders/models/order-item.model';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-order-summary-forms',
  templateUrl: './order-summary-form-generation.component.html',
  styles: []
})
export class OrderSummaryFormGenerationComponent implements OnInit {
  public order: OrderDTO;
  public orderItemOptionalForm: OrderItemsRecordForm[];
  public order1155FormData: OrderItemsRecordForm = new OrderItemsRecordForm();
  public orderItems: Array<OrderItem> = [];
  public pageNumber: number = 1; //start with 1 for form 1155
  public totalNumberOfPages: number;
  constructor(public stateNavigationService: StateNavigationService,
              public viewOrdersService: ViewOrdersService,
              private elementRef: ElementRef,
              private utilService: UtilService) { }

  ngOnInit() {
    this.order = this.viewOrdersService.selectedOrder;
    this.getOrderItemsForms();
    this.get1155FormData();
  }

  public printForms(): void {
    const printStyleNode = document.createElement('style');
    printStyleNode.innerHTML = '@media print {@page{size: 32cm 35cm; margin: 0.8cm 0 0 0; padding-top: 5cm;} br, .card-footer, .card-header {display: none !important;} .card{display: block; border: none}}';
    this.elementRef.nativeElement.appendChild(printStyleNode);
    window.print();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  private getOrderItemsForms(){
    this.orderItemOptionalForm = [];
    if (!this.utilService.isNullOrUndefined(this.order)) {
      this.orderItems = this.order.orderItems;
      const groupedItems = this.getGroupedItemForReport();
      for (let i = 0; i < groupedItems.length; i++) {
        let reportEach: OrderItemsRecordForm = new OrderItemsRecordForm();
        reportEach.callNumber = this.order.callNumber;
        reportEach.contractNumber = this.order.contractNumber;
        reportEach.orderItems = groupedItems[i];
        this.orderItemOptionalForm.push(reportEach);
      }
      this.getReportPageNumer();
    }
  }

  private getGroupedItemForReport(){
    this.orderItems = this.orderItems.slice(1);
    let groupedItems = [];
    let size = 10;
    Array.from({length: Math.ceil(this.orderItems.length / size)}, (val, i) => {
      groupedItems.push(this.orderItems.slice(i * size, i * size + size))
    });
    return groupedItems;
  }

  private getReportPageNumer(){
    for (let i = 0; i < this.orderItemOptionalForm.length; i++) {
      this.pageNumber += 1;
      this.orderItemOptionalForm[i].pageNumber =  this.pageNumber;
    }
    this.totalNumberOfPages = this.orderItemOptionalForm.length + 1; // added 1 for form 1155
  }

  private get1155FormData(){
    if (!this.utilService.isNullOrUndefined(this.order)) {
      this.order1155FormData.orderItems = this.order.orderItems;
      this.order1155FormData.contractNumber = this.order.contractNumber;
      this.order1155FormData.callNumber = this.order.callNumber;
    }
  }
}
