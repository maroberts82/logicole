import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ReleaseEditorComponent } from './release-editor.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';
import {HelpCenterInitServiceMock} from '../../help-center/help-center-init.service.mock';

describe('ReleaseEditorComponent', () => {
  let component: ReleaseEditorComponent;
  let fixture: ComponentFixture<ReleaseEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ ReleaseEditorComponent ],
      providers: [
        LoggerService,
        {provide: HelpCenterInitService, useClass: HelpCenterInitServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReleaseEditorComponent);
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

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
