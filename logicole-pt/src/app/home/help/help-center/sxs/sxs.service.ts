import {Injectable} from '@angular/core';
import {Subject} from 'rxjs';
import {Step} from './models/step.model';
import {StepByStep} from './models/step-by-step.model';
import {take} from 'rxjs/operators';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {LoggerService} from '@lc-logger-service';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManager} from '../../models/asset-manager';

@Injectable({
  providedIn: 'root'
})
export class SxsService {

  public helpAssetFormat: HelpAssetFormat;
  public sxs: StepByStep;
  public currentStep: Step;
  public currentIdx: number;
  public hideZoomControl: boolean  = true;
  private currentStepSource: Subject<Step> = new Subject<Step>();
  private setZoomSource: Subject<number> = new Subject<number>();
  private helpFileType = HelpFileType;

  public currentStep$ = this.currentStepSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();

  constructor(private logger: LoggerService, private helpResourceCacheService: HelpResourceCacheService) {
  }

  public setSXS(assetMgr: AssetManager, sxs: StepByStep) {
    this.sxs = sxs;
    this.preloadImages(assetMgr);
  }

  private preloadImages(assetMgr: AssetManager) {
    this.sxs.steps.forEach((step) => {
      if (step.imageFilename) {
        this.helpResourceCacheService.getFileContentsBase64(assetMgr, this.helpAssetFormat, this.helpFileType.IMG, step.imageFilename).pipe(take(1)).subscribe((data) => {
          step.imageBase64 = 'data:image/png;base64,' + data.base64Str;
          this.captureImageDimensions(step);
        });
      }
    });
  }

  public captureImageDimensions(step: Step) {
    const img = new Image();
    img.onload = () => {
      if (!img.width || !img.height) {
        this.logger.warn('Unable to determine image width and height for image \'' + step.imageURI + '\'');
      }
      step.imageW = img.width;
      step.imageHt = img.height;
      if (this.currentStep && (this.currentStep === step)) {
        this.currentStep = null;
        this.setCurrentStep(step);
      }
    };
    img.src = step.imageBase64;
  }

  public setCurrentStep(step: Step) {
    this.currentStep = step;
    this.currentIdx = (step) ? step.idx : -1;
    this.currentStepSource.next(step);
  }

  public setZoom(percentZoom: number) {
    this.setZoomSource.next(percentZoom);
  }

  public goToNextStep() {
    this.setStepIdx(this.currentIdx + 1);
  }

  public goToPrevStep() {
    this.setStepIdx(this.currentIdx - 1);
  }

  public setStepIdx(idx: number) {
    if (!this.sxs || !this.sxs.steps || (this.sxs.steps.length === 0)) {
      idx = -1;
    } else if (idx < 0) {
      idx = 0;
    } else if (idx >= this.sxs.steps.length) {
      idx = this.sxs.steps.length - 1;
    }
    this.setCurrentStep((idx >= 0) ? this.sxs.steps[idx] : null);
  }

}
