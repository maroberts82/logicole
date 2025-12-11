import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {TestBed} from '@angular/core/testing';
import {ProcedureAttachmentsComponent} from './procedure-attachments.component';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {of} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {Attachment} from '@lc-app-models';

class ProcedureAttachmentsComponentPageObject extends BasePageObject<ProcedureAttachmentsComponent> {
}

describe('ProcedureAttachmentsComponent', () => {
  let test: ComponentTestUtility<ProcedureAttachmentsComponent>;
  let pageObject: ProcedureAttachmentsComponentPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(ProcedureAttachmentsComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    pageObject = new ProcedureAttachmentsComponentPageObject();
    test.component.maintenanceProcedure = new MaintenanceProcedure();
    test.component.maintenanceProcedure.id = 'testId';
    test.component.maintenanceProcedure.attachments = [];
    test.initializeComponent();
  });

  describe('Attachments Component', () => {
    it('Should exist', () => {
      expect(pageObject.getLcAttachments()).toBeTruthy();
    });

    it('Should be configured as Inner Object', () => {
      expect(pageObject.getLcAttachments().isInnerObject).toBe(true);
    });

    it('Should be configured to Show Description Input', () => {
      expect(pageObject.getLcAttachments().showDescriptionInput).toBe(true);
    });

    it('Should be configured as read only if NOT allowed use attachments', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURES_ATTACHMENTS_EDIT).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getLcAttachments().isReadOnly).toBe(true);
    });

    it('Should be configured as read only if maintenance procedure is final', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURES_ATTACHMENTS_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getLcAttachments().isReadOnly).toBe(true);
    });

    it('Should be configured as editable if allowed use attachments and maintenance procedure is a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURES_ATTACHMENTS_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getLcAttachments().isReadOnly).toBe(false);
    });

    it('Should be configured with maxFileSize from API', () => {
      const expected = 10000;
      spyOn(maintenanceProcedureApiService, 'getMaxUploadSize').and.returnValue(of(expected));
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURES_ATTACHMENTS_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getLcAttachments().maxFileSize).toBe(expected);
    });

    it('Should call API saveAttachment on add', () => {
      const addAttachment = spyOn(maintenanceProcedureApiService, 'addAttachment');
      const expected: Attachment = new Attachment();
      pageObject.getLcAttachments().addAttachment.emit(expected);
      expect(addAttachment).toHaveBeenCalledWith(test.component.maintenanceProcedure.id, expected);
    });

    it('Should call API saveAttachment on update', () => {
      const saveAttachment = spyOn(maintenanceProcedureApiService, 'saveAttachment');
      const expected: Attachment = new Attachment();
      pageObject.getLcAttachments().saveAttachment.emit(expected);
      expect(saveAttachment).toHaveBeenCalledWith(test.component.maintenanceProcedure.id, expected);
    });

    it('Should call API removeAttachment on remove', () => {
      const removeAttachment = spyOn(maintenanceProcedureApiService, 'removeAttachment');
      const expected: string = 'testId';
      pageObject.getLcAttachments().removeAttachment.emit(expected);
      expect(removeAttachment).toHaveBeenCalledWith(test.component.maintenanceProcedure.id, expected);
    });
  });
});

