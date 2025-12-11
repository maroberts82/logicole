import {Component, OnInit} from '@angular/core';
import {InvShipment} from '../models/inv-shipment.model';
import {InvShippingService} from '../services/inv-shipping.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-shipment-info',
  templateUrl: 'inv-shipment-info.component.html',
  styles: []
})
export class InvShipmentInfoComponent implements OnInit {

  public selectedShipment: InvShipment;
  public outShipmentCopy: InvShipment;

  public collapseOutShipmentInfoIsOpen: boolean = true;
  public outShipmentActive: boolean = true;
  public confirmingDelete: boolean = false;
  public isOutShipmentInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;
  public outboundShipment: boolean = false;

  public bsValue: Date = new Date();

  public acceptedShipmentStatusTypes: string[] = [
    'PENDING',
    'INITIALIZE',
    'IN-TRANSIT',
    'CANCELLED',
    'COMPLETED',
  ];

  constructor(private invShippingService: InvShippingService, private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.outShipmentCopy = this.invShippingService.getSelectedShipment();
    if (this.outShipmentCopy.shipmentDirection === 'OUTBOUND') {
      this.outboundShipment = true;
      this.outShipmentActive = this.outShipmentCopy.isActive;
    } else {
      this.outboundShipment = false;
    }
    this.selectedShipment = this.invShippingService.getSelectedShipment();
    if (this.selectedShipment.shipStatus === 'PENDING') {
      this.informationSectionEditable = true;
    }
    // this.logger.debug(`InvOutShipmentInfoComponent ngOnInit() - this.outShipmentCopy = ${JSON.stringify(this.outShipmentCopy)}`);
  }

  public goToInformationEditMode() {
    this.selectedShipment = this.invShippingService.getSelectedShipment();
    this.bsValue = new Date(this.selectedShipment.shipmentDate);
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.outShipmentInformationFormIsValid()) {
      this.save();
      this.informationSectionEditable = false;
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvOutShipmentInfoComponent cancelInformationEdit() - this.outShipmentCopy = ${JSON.stringify(this.outShipmentCopy)}`);
    this.selectedShipment.trackingNumber = this.outShipmentCopy.trackingNumber;
    this.selectedShipment.shipmentDate = this.outShipmentCopy.shipmentDate;
    this.selectedShipment.shipperName = this.outShipmentCopy.shipperName;
    this.selectedShipment.shipTo = this.outShipmentCopy.shipTo;
    this.selectedShipment.shipDesc = this.outShipmentCopy.shipDesc;
    this.selectedShipment.shipStatus = this.outShipmentCopy.shipStatus;
    this.selectedShipment.shipType = this.outShipmentCopy.shipType;
    this.selectedShipment.shipCount = this.outShipmentCopy.shipCount;
    this.selectedShipment.isActive = this.outShipmentCopy.isActive;
    this.informationSectionEditable = false;
  }

  public outShipmentInformationFormIsValid() {
    return true;
  }

  public verifyOutShipmentInformationForm() {
    return true;
  }

  public save() {
    if (this.outShipmentInformationFormIsValid()) {
      this.selectedShipment.shipmentDate = this.bsValue.toDateString();
      this.invShippingService.setSelectedShipment(this.selectedShipment);
      this.notificationService.successMsg('The Shipment Information has been saved.');
    }
  }
}
