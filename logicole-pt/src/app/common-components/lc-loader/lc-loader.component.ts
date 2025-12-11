import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoaderService, LoaderState} from '../../services/loader.service';
import {Subject, Subscription} from 'rxjs';
import {LoggerService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-loader',
  templateUrl: './lc-loader.component.html'
})
export class LcLoaderComponent implements OnInit, OnDestroy {

  public loadingAnimation: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private show: boolean = false;
  public showLoader: boolean;

  constructor(private logger: LoggerService, private loaderService: LoaderService) {
  }

  public ngOnInit(): void {
    this.loaderService.loaderState
      .pipe(takeUntil(this.destroy$))
      .subscribe((state: LoaderState) => {
        this.show = state.show;
        if (state.show){
          this.showLoading();
        }else{
          this.hideLoading();
        }
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private showLoading(){
    setTimeout(() => {
      if (this.show) {
        this.loadingAnimation = 'slideInDown';
        this.showLoader = true;
        this.waitSome();
      }
    }, 250);
  }

  private hideLoading(){
    setTimeout(() => {
      if (!this.show) {
        this.loadingAnimation = 'slideOutUp';
        this.waitToClose();
      }
    }, 250);
  }

  private waitSome(){
    // this.logger.info(`${new Date().getMilliseconds()} ---- waiting some ----`);
    setTimeout(() => {
      // this.logger.info(`${new Date().getMilliseconds()} ---- done waiting ----`);
    }, 500);
  }

  private waitToClose() {
    setTimeout(() => {
      this.showLoader = false;
      // this.logger.info(`${new Date().getMilliseconds()} ---- done waiting ----`);
    }, 500);
  }

}
