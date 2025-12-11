import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HtmlComponent} from './html.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {PxPipe} from '../px.pipe';
import {SafeHtmlPipe} from '../safe-html.pipe';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpResourceCacheServiceMock} from '../help-resource-cache.service.mock';
import {AssetManagerCacheService} from '../asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../asset-manager-cache.service.mock';

describe('HtmlComponent', () => {
  let component: HtmlComponent;
  let fixture: ComponentFixture<HtmlComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [HtmlComponent, PxPipe, SafeHtmlPipe],
      providers: [
        LoggerService,
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HtmlComponent);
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
