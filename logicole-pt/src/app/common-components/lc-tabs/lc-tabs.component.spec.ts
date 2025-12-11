import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTabsComponent} from './lc-tabs.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Component} from '@angular/core';
import {LcTabComponent} from './lc-tab/lc-tab.component';

// We need to wrap the LcTabsComponent in this component when testing in order to have something to test
@Component({
  selector: 'test-cmp',
  template: `
    <lc-tabs>
      <lc-tab tabId="test1" text="Test"></lc-tab>
      <lc-tab tabId="test2" text="Test 2"></lc-tab>
    </lc-tabs>`,
})
class TestWrapperComponent {
}

describe('LcTabsComponent', () => {
  let component: LcTabsComponent;
  let fixture: ComponentFixture<TestWrapperComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcTabsComponent, LcTabComponent, TestWrapperComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TestWrapperComponent);
    component = fixture.debugElement.children[0].componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
