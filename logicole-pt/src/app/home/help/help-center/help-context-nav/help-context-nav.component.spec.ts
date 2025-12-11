import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HelpContextNavComponent} from './help-context-nav.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {PxPipe} from '../px.pipe';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../asset-manager-cache.service.mock';

describe('HelpContextNavComponent', () => {
  let component: HelpContextNavComponent;
  let fixture: ComponentFixture<HelpContextNavComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [HelpContextNavComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpContextNavComponent);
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
