import {Component, OnInit} from '@angular/core';
import {NotificationService} from '../../../services/core';
import {UtilService} from '../../../services/util.service';
import {AuthoritativeSourceRef} from './models/authoritative-source-ref';
import {AssetDataManagementService} from './services/asset-data-management.service';

@Component({
  selector: 'asset-data-management',
  templateUrl: './asset-data-management.component.html',
  styles: []
})
export class AssetDataManagementComponent implements OnInit {

  public data: string = 'Assets';
  public maxFileSize: number;
  public authoritativeSourceRefs: AuthoritativeSourceRef[];
  public authoritativeSourceRefOptions: any[];
  public authoritativeSourceCode: string;

  constructor(private assetDataManagementService: AssetDataManagementService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadAuthoritativeSourceRefs();
    this.maxFileSize = 1024;
    this.assetDataManagementService.getMaxUploadSize().subscribe((result) => {
      this.maxFileSize = result;
    }, (error) => {
      this.notificationService.errorMsg('Error loading page');
    });
  }

  private loadAuthoritativeSourceRefs(): void {
    this.assetDataManagementService.getAllAuthoritativeSourceRefs().subscribe(refs => {
      this.authoritativeSourceRefs = this.utilService.sortByName(refs, 'name');
      this.authoritativeSourceRefOptions = this.authoritativeSourceRefs.map(ref => {
        return {
          text: ref.code + ' ' + ref.name,
          value: ref.code
        };
      });
    });
  }

}

