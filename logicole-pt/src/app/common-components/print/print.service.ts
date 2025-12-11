import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class PrintService {

  public header: string = '';
  public footer: string = '';
  public isPrinting: boolean = false;

  public leftFooter: string = null;
  public rightFooter: string = null;


  public reportComponent;


  constructor() { }

  public displayDocument(documentName: string) {
    this.isPrinting = true;
    this.header = documentName;

  }

  public setReportComponent(component: any) {
    this.reportComponent = component;
  }

  // Call directly when data is ready or via user action (a button)
  public onDataReady() {
      window.print();
      this.isPrinting = false;
  }

  public setDocumentFooter(footerText: string) {
    this.leftFooter = null;
    this.rightFooter = null;
    this.footer = footerText;

  }

  public setDocumentLeftAndRightFooters(leftFooterText: string, rightFooterText) {
    this.footer = null;
    this.leftFooter = leftFooterText;
    this.rightFooter = rightFooterText;

  }

}
