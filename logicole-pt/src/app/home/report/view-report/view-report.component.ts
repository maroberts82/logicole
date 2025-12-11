import { Component, OnInit } from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {DomSanitizer} from '@angular/platform-browser';
import { ReportService } from '../services/report.service';

@Component({
  selector: 'lc-view-report',
  templateUrl: './view-report.component.html'
})
export class ViewReportComponent implements OnInit {

  public jasperReport: any;
  public reportName: string;
  public reportFormat: string;
//  imageBlobUrl: string | ArrayBuffer;


  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private domSanitizer: DomSanitizer,
              public reportService: ReportService) {
  }

  public ngOnInit() {
    this.getJasperReport();
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public getJasperReport(): void {
    const reportName = this.reportService.viewReportParameters.reportName;
    const format = this.reportService.viewReportParameters.format;
    // var data = this.inventoryService.getJasperReport(module, reportName, format);

    this.reportService.loadJasperReport().subscribe((data) => {
      let mediaType = '';
      if ( format === 'html') {
        mediaType = 'text/html';
      } else if (format === 'pdf') {
        mediaType = 'application/pdf';
      }
      const file = new Blob([data], {type: mediaType});
      const fileURL = URL.createObjectURL(file);
      // window.open((fileURL));

     /*  if ( format === 'html') {
       document.write(String.fromCharCode.apply(null, new Uint8Array(data)));
       }*/
      this.jasperReport = this.domSanitizer.bypassSecurityTrustResourceUrl(fileURL);
      this.reportName = reportName;
      this.reportFormat = format;
      // this.messageBox.showDialog();

      this.reportService.jasperReport = this.jasperReport;

     // this.createImageFromBlob(file);

      /* var link=document.createElement('a');
       link.href=fileURL;
       link.download=reportName;
       link.target = '_self';
       this.messageBox.msgBoxModalRef.appendChild(link);
       link.click();*/


       if ( format === 'html') {
         const div = document.createElement('div');
        // div.setAttribute("class", "launcher-panel");
         div.classList.add('hidden');
         div.appendChild(this.createReportLink(div, fileURL) );
         document.getElementById('htmlReportContent').appendChild(div);

         /*   var link=document.createElement('a');
            link.href=fileURL;
            link.download=reportName;
            link.target = '_parent';
            document.body.appendChild(link);
            link.click();
            window.URL.revokeObjectURL(fileURL);
            document.body.removeChild(link);*/
     /*    const img = document.createElement("img");
         img.src =fileURL;
         img.height = 60;
         img.onload = function() {
           window.URL.revokeObjectURL(this.src);
         };
         img.click();

         document.body.appendChild(img);*/
       } else {
          window.open((fileURL));
       }


    }, error => this.logger.debug(`Error getting jasper report: ${error}`));

    /* if ( format === 'html') {
     window.open().document.write(data.valueOf());
     }
     else
     this.downloadFile(data);*/


  }

  public createReportLink(container, fileURL) {
    const link = document.createElement('link');

    link.setAttribute('rel', 'import');
    link.setAttribute('href', fileURL);
    link.setAttribute('async', '');

    link.onload = function () {
        container.appendChild((link as any).import.querySelector('body'));
    };
    return link;
  }

 /* createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener("load", () => {
      this.imageBlobUrl = reader.result;
    }, false);
    if (image) {
      reader.readAsDataURL(image);
    }
  }*/

  /* public getReportContent() {
   var frame = document.createElement('iframe');
   frame.src = this.domSanitizer.bypassSecurityTrustResourceUrl(this.jasperReport).toString();
   return frame;
   }*/


/*  private downloadFile(data){
    var blob = new Blob([data], {type: 'application/pdf'});
    //saveAs(blob, 'report.pdf');
    var url= window.URL.createObjectURL(blob);
    window.open(url);
  }*/

}
