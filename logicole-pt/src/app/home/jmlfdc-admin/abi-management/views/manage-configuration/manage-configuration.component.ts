import {Component, OnInit} from '@angular/core';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {AbiConfigurationSettings} from '../../models/abi-configuration-settings.model';
import {AbiConfigurationManagerApiService} from '../../services/abi-configuration-manager-api.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiDeltaManagementApiService} from '../../services/abi-delta-management-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-manage-configuration',
  templateUrl: './manage-configuration.component.html'
})
export class ManageConfigurationComponent implements OnInit {

  public settings: AbiConfigurationSettings;
  public initialSettings: AbiConfigurationSettings;
  public deltaRequestRetentionValue: number;
  public stagingRequestRetentionValue: number;
  public numDeltaRequestsToPurge: number;
  public numStagingRequestsToPurge: number;
  public isGhxAutomoveIsEnabled: boolean;
  public isScriptProAutomoveIsEnabled: boolean;

  constructor(private loggerService: LoggerService,
              private notificationService: NotificationService,
              private abiConfigurationManagerService: AbiConfigurationManagerApiService,
              private abiUtilityService: AbiUtilityApiService,
              private abiDeltaManagementService: AbiDeltaManagementApiService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.onReloadSettingsClicked();
  }

  public enableGhxAutomoveClicked(): void {
    this.settings.GhxAutomoveIsEnabled.value = (this.isGhxAutomoveIsEnabled).toString();
  }

  public enableScriptProAutomoveClicked(): void {
    this.settings.ScriptProAutomoveIsEnabled.value = (this.isScriptProAutomoveIsEnabled).toString();
  }

  public onReloadSettingsClicked(): void {
    this.abiConfigurationManagerService.getABiConfigurationSettings().subscribe(response => {
      this.settings = response;
      this.initialSettings = this.utilService.deepCopy(this.settings);
      this.deltaRequestRetentionValue = Number(this.initialSettings.DeltaRequestRetention.value);
      this.stagingRequestRetentionValue = Number(this.initialSettings.StagingRequestRetention.value);
      this.isGhxAutomoveIsEnabled = this.initialSettings.GhxAutomoveIsEnabled.value === 'true';
      this.isScriptProAutomoveIsEnabled = this.initialSettings.ScriptProAutomoveIsEnabled.value === 'true';
      this.onDeltaRequestRetentionChanged(this.deltaRequestRetentionValue);
      this.onStagingRequestRetentionChanged(this.stagingRequestRetentionValue);
    });
  }

  public onSaveSettingsClicked(): void {
    this.abiConfigurationManagerService.updateABiConfigurationSettings(this.settings).subscribe(() => {
      this.notificationService.successMsg('The updated settings have been saved.', null);
      this.initialSettings = this.utilService.deepCopy(this.settings);
    });
  }

  public isSaveSettingsDisabled(): boolean {
    return JSON.stringify(this.settings) === JSON.stringify(this.initialSettings);
  }

  public onDeltaRequestRetentionChanged(value): void {
    this.deltaRequestRetentionValue = value;
    if (!this.abiUtilityService.isNullOrUndefined(this.deltaRequestRetentionValue)) {
      this.settings.DeltaRequestRetention.value = this.deltaRequestRetentionValue.toString();
      this.abiDeltaManagementService.getPriorDeltaRequestCount(this.deltaRequestRetentionValue).subscribe(response => {
        this.numDeltaRequestsToPurge = response;
      });
    }
  }

  public onStagingRequestRetentionChanged(value): void {
    this.stagingRequestRetentionValue = value;
    if (!this.abiUtilityService.isNullOrUndefined(this.stagingRequestRetentionValue)) {
      this.settings.StagingRequestRetention.value = this.stagingRequestRetentionValue.toString();
      this.abiStagingManagementService.getPriorStagingRequestCount(this.stagingRequestRetentionValue).subscribe(response => {
        this.numStagingRequestsToPurge = response;
      });
    }
  }

  public onPurgeDeltaRequestEntriesClicked(): void {
    this.abiDeltaManagementService.deletePriorDeltaRequests(this.deltaRequestRetentionValue).subscribe(response => {
      const numDeleted: number = response;
      this.notificationService.successMsg('Delta Requests older than ' + numDeleted + ' days have been deleted.');
      this.onDeltaRequestRetentionChanged(this.deltaRequestRetentionValue);
    });
  }

  public onPurgeStagingRequestEntriesClicked(): void {
    this.abiStagingManagementService.deletePriorStagingRequests(this.stagingRequestRetentionValue).subscribe(response => {
      const numDeleted: number = response;
      this.notificationService.successMsg('Staging Requests older than ' + numDeleted + ' days have been deleted.');
      this.onStagingRequestRetentionChanged(this.stagingRequestRetentionValue);
    });
  }

}
