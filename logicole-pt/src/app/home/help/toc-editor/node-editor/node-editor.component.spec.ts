import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NodeEditorComponent} from './node-editor.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';

describe('NodeEditorComponent', () => {
  let component: NodeEditorComponent;
  let fixture: ComponentFixture<NodeEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NodeEditorComponent],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NodeEditorComponent);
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
