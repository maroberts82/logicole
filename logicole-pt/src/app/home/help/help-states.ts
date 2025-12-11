import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {HelpComponent} from './help.component';
import {HelpBuilderComponent} from './help-builder/help-builder.component';
import {ContentUploadComponent} from './help-builder/content-upload/content-upload.component';
import {TocEditorComponent} from './toc-editor/toc-editor.component';
import {HelpCenterImportExportComponent} from './help-center-import-export/help-center-import-export.component';
import {HelpContentReportComponent} from './help-content-report/help-content-report.component';
import {HelpContextMapReportComponent} from './help-context-map-report/help-context-map-report.component';
import {HelpCenterPackageUploadComponent} from './help-center-package-upload/help-center-package-upload.component';
import {AssetEditorComponent} from './help-builder/asset-editor/asset-editor.component';
import {ReleaseEditorComponent} from './help-builder/release-editor/release-editor.component';


export const HELP_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.HELP_ROOT.url,
  name: RouteConstants.HELP_ROOT.name,
  component: HelpComponent,
  data: {'route': RouteConstants.HELP_ROOT}
};

export const HELP_BUILDER: Ng2StateDeclaration = {
  url: RouteConstants.HELP_BUILDER.url,
  name: RouteConstants.HELP_BUILDER.name,
  component: HelpBuilderComponent,
  data: {'route': RouteConstants.HELP_BUILDER}
};

export const HELP_TOC_EDITOR: Ng2StateDeclaration = {
  url: RouteConstants.HELP_TOC_EDITOR.url,
  name: RouteConstants.HELP_TOC_EDITOR.name,
  component: TocEditorComponent,
  data: {'route': RouteConstants.HELP_TOC_EDITOR}
};

export const HELP_CONTENT_REPORT: Ng2StateDeclaration = {
  url: RouteConstants.HELP_CONTENT_REPORT.url,
  name: RouteConstants.HELP_CONTENT_REPORT.name,
  component: HelpContentReportComponent,
  data: {'route': RouteConstants.HELP_CONTENT_REPORT}
};

export const HELP_CONTEXT_MAP_REPORT: Ng2StateDeclaration = {
  url: RouteConstants.HELP_CONTEXT_MAP_REPORT.url,
  name: RouteConstants.HELP_CONTEXT_MAP_REPORT.name,
  component: HelpContextMapReportComponent,
  data: {'route': RouteConstants.HELP_CONTEXT_MAP_REPORT}
};

export const CONTENT_UPLOAD: Ng2StateDeclaration = {
  url: RouteConstants.HELP_CONTENT_UPLOAD.url,
  name: RouteConstants.HELP_CONTENT_UPLOAD.name,
  component: ContentUploadComponent,
  data: {'route': RouteConstants.HELP_CONTENT_UPLOAD}
};

export const ASSET_EDIT: Ng2StateDeclaration = {
  url: RouteConstants.HELP_ASSET_EDIT.url,
  name: RouteConstants.HELP_ASSET_EDIT.name,
  component: AssetEditorComponent,
  data: {'route': RouteConstants.HELP_ASSET_EDIT}
};

export const RELEASE_EDITOR: Ng2StateDeclaration = {
  url: RouteConstants.HELP_RELEASE_EDITOR.url,
  name: RouteConstants.HELP_RELEASE_EDITOR.name,
  component: ReleaseEditorComponent,
  data: {'route': RouteConstants.HELP_RELEASE_EDITOR}
};

export const HELP_CENTER_IMPORT_EXPORT: Ng2StateDeclaration = {
  url: RouteConstants.HELP_CENTER_IMPORT_EXPORT.url,
  name: RouteConstants.HELP_CENTER_IMPORT_EXPORT.name,
  component: HelpCenterImportExportComponent,
  data: {'route': RouteConstants.HELP_CENTER_IMPORT_EXPORT}
};

export const PACKAGE_UPLOAD: Ng2StateDeclaration = {
  url: RouteConstants.HELP_PACKAGE_UPLOAD.url,
  name: RouteConstants.HELP_PACKAGE_UPLOAD.name,
  component: HelpCenterPackageUploadComponent,
  data: {'route': RouteConstants.HELP_PACKAGE_UPLOAD}
};

export const HelpStates: Ng2StateDeclaration[] = [
  HELP_ROOT,
  HELP_BUILDER,
  HELP_TOC_EDITOR,
  RELEASE_EDITOR,
  HELP_CENTER_IMPORT_EXPORT,
  HELP_CONTENT_REPORT,
  HELP_CONTEXT_MAP_REPORT,
  CONTENT_UPLOAD,
  ASSET_EDIT,
  PACKAGE_UPLOAD
];
