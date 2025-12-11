import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcProductComponent} from './lc-product.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../pipes/pipes.module';
import {HttpTestModule} from '@lc-test-modules';
import {FileManagerService} from '../../services/file-manager.service';
import {FileManagerServiceMock} from '../../services/file-manager.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {LcLoadingIconComponent} from '@lc-common-components';
import {Item} from '../../home/catalog/models/item.model';

describe('LcProductComponent', () => {
  let component: LcProductComponent;
  let fixture: ComponentFixture<LcProductComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule, HttpTestModule.forRoot()],
      declarations: [LcProductComponent, LcLoadingIconComponent],
      providers: [LoggerService, {provide: FileManagerService, useClass: FileManagerServiceMock}],
      schemas: []
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcProductComponent);
    component = fixture.componentInstance;
    component.product = new Item();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
