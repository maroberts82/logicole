import { Injectable } from '@angular/core';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {HelpFileRefData} from '../models/help-file-ref-data.model';
import {HelpContentType} from '../models/help-content-type.enum';
import {LoggerService, NotificationService} from '@lc-services/*';
import {HelpFileType} from '../models/help-file-type.enum';
import {HelpUtil} from '../models/help-util';
import {flatMap, take} from 'rxjs/operators';
import {HelpCenterService} from '../help-center/help-center.service';
import {StepByStep} from '../help-center/sxs/models/step-by-step.model';
import {Observable, of} from 'rxjs';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {AssetManager} from '../models/asset-manager';

@Injectable({
  providedIn: 'root'
})
export class HelpPublisherService {

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpCenterService: HelpCenterService) { }


  public publishIfAllFilesPresent(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileRefData: HelpFileRefData[]): Observable<HelpAssetFormat> {
    const missingFiles = this.getMissingContentFileList(fileRefData);

    if (missingFiles.length > 0) {
      this.notificationService.errorMsg('Unable to publish.  Missing required files: ' + missingFiles.join());
      return of(null);
    } else if (helpAssetFormat.formatType === HelpContentType.SXS) {
      return this.publishIfAllSXSImagesUploaded(assetMgr, helpAssetFormat, fileRefData);
    } else if (helpAssetFormat.formatType === HelpContentType.HTML) {
      return this.publishIfAllHTMLImagesUploaded(assetMgr, helpAssetFormat, fileRefData);
    } else {
      return this.publish(assetMgr, helpAssetFormat);
    }
  }

  private getMissingContentFileList(fileRefData: HelpFileRefData[]): string[] {
    const missingFiles = [];
    for (let i = 0; i < fileRefData.length; i++) {
      if (!fileRefData[i].fileExists) {
        missingFiles.push(fileRefData[i].name);
      }
    }
    return missingFiles;
  }

  private publishIfAllSXSImagesUploaded(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileRefData: HelpFileRefData[]): Observable<HelpAssetFormat> {
    return this.helpCenterService.getFileContents(assetMgr, helpAssetFormat, HelpFileType.JSON).pipe(
      flatMap((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('SXS JSON file for id \'' + helpAssetFormat.assetId + '\' appears to be missing or zero length.');
          return of(null);
        }
        const imgList = this.getSXSImageList((data) ? HelpUtil.bin2String(data) : '');
        return this.publishIfAllFilesUploaded(assetMgr, helpAssetFormat, fileRefData, imgList);
      }),
      take(1));
  }

  private publishIfAllHTMLImagesUploaded(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileRefData: HelpFileRefData[]): Observable<HelpAssetFormat> {
    return this.helpCenterService.getFileContents(assetMgr, helpAssetFormat, HelpFileType.HTML).pipe(
      flatMap((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('HTML file for id \'' + helpAssetFormat.assetId + '\' appears to be missing or zero length.');
        }
        const imgList = this.getHTMLImageList((data) ? HelpUtil.bin2String(data) : '');
        return this.publishIfAllFilesUploaded(assetMgr, helpAssetFormat, fileRefData, imgList);
      }),
      take(1));
  }

  private getSXSImageList(jsonStr: string): string[] {
    const list = [];
    const sxs = new StepByStep(HelpUtil.parseJSONStr(jsonStr, this.logger));
    for (let i = 0; i < sxs.steps.length; i++) {
      if (sxs.steps[i].imageFilename) {
        list.push(sxs.steps[i].imageFilename);
      }
    }
    return list;
  }

  private getHTMLImageList(htmlStr: string): string[] {
    const list = [];
    const myRegexp = /imgName: '(.+?)'/g;
    let match;

    while ((match = myRegexp.exec(htmlStr)) !== null) {
      list.push(match[1]);
    }
    return list;
  }

  private publishIfAllFilesUploaded(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileRefData: HelpFileRefData[], fileList: string[]): Observable<HelpAssetFormat> {
    const missingFiles = [];

    for (let i = 0; i < fileList.length; i++) {
      if (!this.isFileUploaded(fileList[i], fileRefData)) {
        missingFiles.push(fileList[i]);
      }
    }

    if (missingFiles.length > 0) {
      this.notificationService.errorMsg('Unable to publish.  Missing image files: ' + missingFiles.join(', '));
      return of(null);
    } else {
      return this.publish(assetMgr, helpAssetFormat);
    }
  }

  private isFileUploaded(fileName: string, fileRefData: HelpFileRefData[]): boolean {
    for (let i = 0; i < fileRefData.length; i++) {
      if (fileRefData[i].name === fileName) {
        return fileRefData[i].fileExists;
      }
    }
    return false;
  }

  private publish(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<HelpAssetFormat> {
    return this.assetManagerCacheService.publishHelpAssetFormat(assetMgr, helpAssetFormat);
  }

}
