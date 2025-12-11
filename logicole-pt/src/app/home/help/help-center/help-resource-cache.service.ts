import { Injectable } from '@angular/core';
import {CachedResource} from '../models/cached-resource.model';
import {LoggerService} from '@lc-logger-service';
import {Observable, of, Subject} from 'rxjs';
import {HelpUtil} from '../models/help-util';
import {HelpCenterService} from './help-center.service';
import {take, tap} from 'rxjs/operators';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {AssetManager} from '../models/asset-manager';

@Injectable({
  providedIn: 'root'
})
export class HelpResourceCacheService {

  public static DFLT_CACHE_SIZE_LIMIT: number = 100000000;
  public static DFLT_CULLING_AGE_THRESHOLD_MIN: number = 10;

  private serviceName: string = 'HelpResourceCacheService';

  private cacheHash: {[key: string]: CachedResource} = {};
  private totalSize: number = 0;
  private lastEntryTime: number = 0;
  private cullPending: boolean = false;

  private cacheSizeLimit: number = HelpResourceCacheService.DFLT_CACHE_SIZE_LIMIT;
  private cullingAgeThresholdMin: number = HelpResourceCacheService.DFLT_CULLING_AGE_THRESHOLD_MIN;

  constructor(private logger: LoggerService,
              private helpCenterService: HelpCenterService) {
    logger.debug(`${this.serviceName} - Start`);

    this.helpCenterService.getCacheSizeLimit().pipe(take(1)).subscribe((val) => {
      this.cacheSizeLimit = (val) ? val : this.cacheSizeLimit;
    });
    this.helpCenterService.getCullingAgeThresholdMin().pipe(take(1)).subscribe((val) => {
      this.cullingAgeThresholdMin = (val) ? val : this.cullingAgeThresholdMin;
    });
  }


  public getFileContentsBase64(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    const path = (fileName) ? this.helpCenterService.getFilePath(assetMgr, helpAssetFormat, fileType) + '/' + fileName : this.helpCenterService.getFilePathAndName(assetMgr, helpAssetFormat, fileType);
    const cachedData = this.getResource(path);

    if (cachedData) {
      return of(cachedData);
    } else {
      return this.helpCenterService.getFileContentsBase64(assetMgr, helpAssetFormat, fileType, fileName).pipe(tap((data) => {
        this.addCachedResource(path, fileType, data, true);
      }));
    }
  }

  public getFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    const path = (fileName) ? this.helpCenterService.getFilePath(assetMgr, helpAssetFormat, fileType) + '/' + fileName : this.helpCenterService.getFilePathAndName(assetMgr, helpAssetFormat, fileType);
    const cachedData = this.getResource(path);

    if (cachedData) {
      return of(cachedData);
    } else {
      return this.helpCenterService.getFileContents(assetMgr, helpAssetFormat, fileType, fileName).pipe(tap((data) => {
          this.addCachedResource(path, fileType, data, false);
      }));
    }
  }

  private getResource(key: string): string {
    const cachedResource = this.cacheHash[key];
    if (cachedResource) {
      cachedResource.usageCount++;
      cachedResource.lastUsed = Date.now();
    }
    return (cachedResource) ? cachedResource.data : null;
  }

  private addCachedResource(key: string, fileType: string, data: any, isBase64: boolean) {
    const item = new CachedResource(key, fileType, data, isBase64);
    this.cacheHash[key] = item;
    this.totalSize += item.size;
    this.lastEntryTime = item.created;
    if (this.totalSize > this.cacheSizeLimit) {
      if (!this.cullPending) {
        this.cullPending = true;
        // Reason for Timeout:
        // The purpose of this service is to cache file contents to reduce repeated calls to the BT
        // for the same resources.  This should not only reduce overall number of calls to the BT,
        // it should also help render help content more quickly.
        // When we reach the threshold that triggers us to clear out the cache, use a Timeout()
        // to invoke the cullCache() method so we don't delay returning and rendering the content
        // while we cull the cache.
        setTimeout(() => {
          this.cullCache();
        }, 0);
      }
    }
  }

  private cullCache() {
    const now: number = Date.now();
    const ageLimit: number = this.cullingAgeThresholdMin * 60 * 1000;
    let itemCount: number = 0;

    for (const key in this.cacheHash) {
      if (this.cacheHash.hasOwnProperty(key)) {
        const item = this.cacheHash[key];
        if ((now - item.lastUsed) > ageLimit) {
          this.removeCachedItem(item);
        } else {
          itemCount++;
        }
      }
    }
    this.logger.debug('Help Resource cache culling complete. ' + itemCount + ' items remaining in cache, size = ' + this.totalSize);
    this.cullPending = false;
    this.checkSize();
  }

  private clearAll() {
    this.cacheHash = {};
    this.totalSize = 0;
    this.lastEntryTime = 0;
  }

  private removeCachedItem(item: CachedResource) {
    delete(this.cacheHash[item.key]);
    this.totalSize -= item.size;
  }

  private checkSize() {
    let size: number = 0;
    for (const key in this.cacheHash) {
      if (this.cacheHash.hasOwnProperty(key)) {
        size += this.cacheHash[key].size;
      }
    }
    if (size !== this.totalSize) {
      this.logger.warn('Help Resource cache size not in sync with cache, ' + this.totalSize + ' vs. ' + size);
      this.totalSize = size;
    }
  }

}
