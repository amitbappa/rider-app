package com.orangejumbo.bazaarilla.rider

import com.orangejumbo.bazaarilla.rider.model.MoneySummary
import com.orangejumbo.bazaarilla.rider.ui.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.coroutines.*

class EarningsLoaderTest {
 @Test fun loadingSuccessAndEmptySummaryArePublished()=runBlocking { val states=mutableListOf<EarningsLoadState>();val loader=EarningsLoader(this,{MoneySummary()},states::add);loader.load("TODAY",true);assertTrue(states.last().loading);yield();assertNotNull(states.last().summary);assertFalse(states.last().loading) }
 @Test fun offlineAndNetworkErrorsDoNotShowOldAmounts()=runBlocking { val states=mutableListOf<EarningsLoadState>();val loader=EarningsLoader(this,{throw IllegalStateException("test")},states::add);loader.load("TODAY",false);assertTrue(states.last().error!!.contains("offline"));assertNull(states.last().summary);loader.load("TODAY",true);yield();assertNotNull(states.last().error);assertNull(states.last().summary) }
 @Test fun latePreviousPeriodCannotReplaceCurrentFinancialStatement()=runBlocking {val waits=mutableMapOf<String,Continuation<MoneySummary>>();val states=mutableListOf<EarningsLoadState>();val loader=EarningsLoader(this,{p->suspendCoroutine{waits[p]=it}},states::add);loader.load("TODAY",true);yield();loader.load("MONTH",true);yield();val current=MoneySummary(totalEarnings=java.math.BigDecimal("20"));waits.getValue("MONTH").resume(current);yield();waits.getValue("TODAY").resume(MoneySummary(totalEarnings=java.math.BigDecimal("99")));yield();assertEquals(current,states.last().summary)}
 @Test fun accountChangeRejectsAnAlreadyRunningOldAccountResponse()=runBlocking {var pending:Continuation<MoneySummary>?=null;val states=mutableListOf<EarningsLoadState>();val loader=EarningsLoader(this,{suspendCoroutine{pending=it}},states::add);loader.load("TODAY",true);yield();loader.clear();pending!!.resume(MoneySummary());yield();assertNull(states.last().summary);assertFalse(states.last().loading)}
}
