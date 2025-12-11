import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {XwImageComponent} from './xw-image.component';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CrosswalkService} from '../crosswalk.service';
import {CrosswalkServiceMock} from '../crosswalk.service.mock';
import {PxPipe} from '../../px.pipe';

describe('XwImageComponent', () => {
  let component: XwImageComponent;
  let fixture: ComponentFixture<XwImageComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ XwImageComponent, PxPipe ],
      providers: [
        LoggerService,
        {provide: CrosswalkService, useClass: CrosswalkServiceMock}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(XwImageComponent);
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
