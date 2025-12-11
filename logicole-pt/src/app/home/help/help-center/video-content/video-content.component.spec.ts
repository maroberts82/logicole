import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {VideoContentComponent} from './video-content.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpResourceCacheServiceMock} from '../help-resource-cache.service.mock';

describe('VideoContentComponent', () => {
  let component: VideoContentComponent;
  let fixture: ComponentFixture<VideoContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [VideoContentComponent],
      providers: [
        LoggerService,
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VideoContentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
