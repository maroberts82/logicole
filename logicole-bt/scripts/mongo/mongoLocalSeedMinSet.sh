#!/bin/sh
#
# =====================================================================================================================================
# Name:    mongoLocalSeedMinSet.sh
#
# Purpose: Seed only specific, essential databases by calling mongoLocalSeed.sh, passing in default record threshold and database name
# =====================================================================================================================================================================================

current_time=`date`
current_user=`whoami`

echo
echo
echo =================================================================================================================================
echo mongoLocalSeedMinSet.sh script initiated ${current_time} by user ${current_user}
echo =================================================================================================================================

./mongoLocalSeed.sh 20000 dmlesUser
./mongoLocalSeed.sh 20000 dmlesOrganization
