package com.example

import com.example.data.model.AccountWallet
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.data.model.InvestmentPlatform
import com.example.data.repository.FinanceRepository
import com.example.ui.screens.buildInvestmentPocketGroups
import com.example.util.MarketCatalogData
import com.example.util.MarketDataService
import com.example.util.MutualFundCatalogData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MarketCatalogAndPocketTest {

    @Test
    fun testCuratedStocksCatalogCoverageAndValidity() {
        val stocks = MarketCatalogData.curatedGlobalStocks
        assertTrue("Expected >= 500 curated stocks, got ${stocks.size}", stocks.size >= 500)
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "BBCA" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "SUPA" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "EMAS" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "YUPI" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "FORE" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "BJBR" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "BYAN" })
        assertTrue(stocks.any { it.marketCode == "IDX" && it.ticker == "DCII" })
        assertTrue(stocks.any { it.marketCode == "US" && it.ticker == "AAPL" })
        assertTrue(stocks.any { it.marketCode == "MY" })
        assertTrue(stocks.any { it.marketCode == "PH" })
        assertTrue(stocks.all { it.ticker.isNotBlank() && it.companyName.isNotBlank() && it.idrPrice > 0.0 })

        val uniqueKeys = stocks.map { "${it.marketCode}:${it.ticker}" }.toSet()
        assertEquals("Duplicate stock ticker/market keys detected", stocks.size, uniqueKeys.size)

        val instantIdx = MarketDataService.getInstantStocks("", com.example.util.StockMarketRegion.IDX)
        assertTrue("Expected >= 450 instant IDX stocks, got ${instantIdx.size}", instantIdx.size >= 450)
    }

    @Test
    fun testCuratedMutualFundsCatalogCoverageAndValidity() {
        val funds = MutualFundCatalogData.curatedMutualFunds
        assertTrue("Expected >= 400 curated mutual funds, got ${funds.size}", funds.size >= 400)
        assertTrue(funds.any { it.assetType == InvestmentAssetType.REKSADANA_PASAR_UANG })
        assertTrue(funds.any { it.assetType == InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP })
        assertTrue(funds.any { it.assetType == InvestmentAssetType.REKSADANA_CAMPURAN })
        assertTrue(funds.any { it.assetType == InvestmentAssetType.REKSADANA_SAHAM })
        assertTrue(funds.all { it.productId.isNotBlank() && it.name.isNotBlank() && it.navPrice > 0.0 })

        val trimegahSyariah = funds.firstOrNull {
            it.name.equals("Trimegah Dana Tetap Syariah Kelas A", ignoreCase = true)
        }
        assertTrue("Trimegah Dana Tetap Syariah Kelas A missing", trimegahSyariah != null)
        assertEquals(InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP, trimegahSyariah?.assetType)
        assertTrue("Trimegah Dana Tetap Syariah Kelas A must be Syariah", trimegahSyariah?.isSyariah == true)

        val growObligasi = funds.firstOrNull {
            it.name.equals("Grow Obligasi Optima Dinamis Kelas O", ignoreCase = true)
        }
        assertTrue("Grow Obligasi Optima Dinamis Kelas O missing", growObligasi != null)
        assertEquals(InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP, growObligasi?.assetType)

        val growSriKehati = funds.firstOrNull {
            it.name.equals("Grow SRI KEHATI Kelas O", ignoreCase = true)
        }
        assertTrue("Grow SRI KEHATI Kelas O missing", growSriKehati != null)
        assertEquals(InvestmentAssetType.REKSADANA_SAHAM, growSriKehati?.assetType)

        val uniqueIds = funds.map { it.productId }.toSet()
        assertEquals("Duplicate mutual fund productId detected", funds.size, uniqueIds.size)

        val instantAll = MarketDataService.getInstantMutualFunds("", null)
        assertTrue("Expected >= 400 instant mutual funds, got ${instantAll.size}", instantAll.size >= 400)
        assertTrue(MarketDataService.getInstantMutualFunds("Trimegah Dana Tetap Syariah Kelas A", null).isNotEmpty())
        assertTrue(MarketDataService.getInstantMutualFunds("Grow Obligasi Optima Dinamis Kelas O", null).isNotEmpty())
        assertTrue(MarketDataService.getInstantMutualFunds("Grow SRI KEHATI Kelas O", null).isNotEmpty())
    }

    @Test
    fun testMultiProductMutualFundPocketAccumulatesPnLAndRenamesCleanly() {
        val repo = FinanceRepository()
        repo.addWallet(AccountWallet(name = "BCA Pocket Test", balance = 10_000_000.0))

        // Produk 1: Reksa Dana Pasar Uang di kantong "Tabungan"
        val idRdpu = repo.addInvestmentAsset(
            asset = InvestmentAsset(
                name = "Sucorinvest Money Market Fund",
                ticker = "SCMMF",
                assetType = InvestmentAssetType.REKSADANA_PASAR_UANG,
                platform = InvestmentPlatform.BIBIT,
                quantity = 1_000.0,
                averageBuyPrice = 1_000.0,
                currentPrice = 1_050.0,
                pocketName = "Tabungan"
            ),
            deductFromWalletName = "BCA Pocket Test"
        )

        // Produk 2: Reksa Dana Saham di kantong yang sama ("tabungan" case-insensitive match)
        val idRds = repo.addInvestmentAsset(
            asset = InvestmentAsset(
                name = "Sucorinvest Equity Fund",
                ticker = "SCEF",
                assetType = InvestmentAssetType.REKSADANA_SAHAM,
                platform = InvestmentPlatform.BIBIT,
                quantity = 1_000.0,
                averageBuyPrice = 2_000.0,
                currentPrice = 2_350.0,
                pocketName = "tabungan"
            ),
            deductFromWalletName = "BCA Pocket Test"
        )

        assertTrue(idRdpu != idRds)
        assertEquals(2, repo.investmentAssets.value.count { !it.isDeleted })

        val (pocketGroups, standalone) = buildInvestmentPocketGroups(repo.investmentAssets.value)
        assertEquals(0, standalone.size)
        assertEquals(1, pocketGroups.size)

        val pocket = pocketGroups.first()
        assertEquals(2, pocket.productCount)
        assertEquals(3_000_000.0, pocket.totalInvestedCapital, 0.01)
        assertEquals(3_400_000.0, pocket.totalCurrentValue, 0.01)
        assertEquals(400_000.0, pocket.totalUnrealizedProfitLoss, 0.01)
        assertEquals((400_000.0 / 3_000_000.0) * 100.0, pocket.totalUnrealizedProfitLossPercent, 0.001)
        assertTrue(pocket.isProfit)

        // Membeli produk yang sama ke kantong yang sama harus merge unit, bukan duplikat baris
        val mergedId = repo.addInvestmentAsset(
            asset = InvestmentAsset(
                name = "Sucorinvest Money Market Fund",
                ticker = "SCMMF",
                assetType = InvestmentAssetType.REKSADANA_PASAR_UANG,
                platform = InvestmentPlatform.BIBIT,
                quantity = 500.0,
                averageBuyPrice = 1_050.0,
                currentPrice = 1_050.0,
                pocketName = "Tabungan"
            ),
            deductFromWalletName = "BCA Pocket Test"
        )
        assertEquals(idRdpu, mergedId)
        val (afterMergePockets, _) = buildInvestmentPocketGroups(repo.investmentAssets.value)
        assertEquals(2, afterMergePockets.first().productCount)

        // Rename kantong memperbarui semua produk di dalamnya
        repo.renameInvestmentPocket("Tabungan", "Dana Darurat")
        val (renamedPockets, _) = buildInvestmentPocketGroups(repo.investmentAssets.value)
        assertEquals(1, renamedPockets.size)
        assertEquals("Dana Darurat", renamedPockets.first().pocketName)
        assertEquals(2, renamedPockets.first().productCount)
    }

    @Test
    fun testParsePasardanaFundsJsonHandlesArrayAndWrappedPayloads() {
        val wrappedJson = """
            {
              "Data": [
                {
                  "Id": 2214,
                  "Code": "SCMMF",
                  "Name": "Sucorinvest Money Market Fund",
                  "InvestmentManagementName": "PT Sucorinvest Asset Management",
                  "FundType": 1,
                  "IsSharia": false,
                  "NewestNav": 1875.42,
                  "NewestNavDate": "2026-12-17T00:00:00",
                  "OneYear": 5.68
                },
                {
                  "Id": 3105,
                  "Name": "BNP Paribas Pesona Syariah",
                  "InvestmentManagementName": "PT BNP Paribas Asset Management",
                  "FundTypeName": "Saham",
                  "NewestNav": 2510.15,
                  "NewestNavDate": "2026-12-16",
                  "OneYear": 8.25
                }
              ]
            }
        """.trimIndent()

        val parsed = MarketDataService.parsePasardanaFundsJson(wrappedJson)
        assertEquals(2, parsed.size)

        val rdpu = parsed[0]
        assertEquals("2214", rdpu.productId)
        assertEquals("SCMMF", rdpu.productCode)
        assertEquals(InvestmentAssetType.REKSADANA_PASAR_UANG, rdpu.assetType)
        assertEquals(1875.42, rdpu.navPrice, 0.001)
        assertEquals("2026-12-17", rdpu.navDateLabel)
        assertEquals(5.68, rdpu.return1YPercent, 0.001)
        assertTrue(rdpu.isLiveFromServer)

        val rds = parsed[1]
        assertEquals("PD3105", rds.productCode)
        assertEquals(InvestmentAssetType.REKSADANA_SAHAM, rds.assetType)
        assertTrue(rds.isSyariah)
    }

    @Test
    fun testParsePasardanaStocksJsonParsesAllFieldsCleanly() {
        val stocksJson = """
            [
              {
                "Code": "BBCA",
                "Name": "Bank Central Asia Tbk",
                "Last": 9925.0,
                "PercentChange": 1.28
              },
              {
                "code": "IDX:BUMI.JK",
                "companyName": "Bumi Resources Tbk",
                "AdjustedClosingPrice": 142.0,
                "OneDay": -2.07
              }
            ]
        """.trimIndent()

        val parsed = MarketDataService.parsePasardanaStocksJson(stocksJson)
        assertEquals(2, parsed.size)
        assertEquals("BBCA", parsed[0].ticker)
        assertEquals("Bank Central Asia Tbk", parsed[0].companyName)
        assertEquals(9925.0, parsed[0].idrPrice, 0.01)
        assertEquals(1.28, parsed[0].changePercent, 0.01)
        assertTrue(parsed[0].isLiveFromServer)

        assertEquals("BUMI", parsed[1].ticker)
        assertEquals(142.0, parsed[1].idrPrice, 0.01)
        assertEquals(-2.07, parsed[1].changePercent, 0.01)
    }

    @Test
    fun testParseIdxOfficialStocksJson() {
        val summaryPayload = """
            {
              "data": [
                {
                  "StockCode": "SUPA",
                  "StockName": "Super Bank Indonesia Tbk",
                  "Close": 1250.0,
                  "Previous": 1000.0,
                  "Change": 250.0
                }
              ]
            }
        """.trimIndent()
        val parsedSummary = MarketDataService.parseIdxOfficialStocksJson(summaryPayload)
        assertEquals(1, parsedSummary.size)
        assertEquals("SUPA", parsedSummary[0].ticker)
        assertEquals("Super Bank Indonesia Tbk", parsedSummary[0].companyName)
        assertEquals(1250.0, parsedSummary[0].idrPrice, 0.01)
        assertEquals(25.0, parsedSummary[0].changePercent, 0.01)
        assertTrue(parsedSummary[0].isLiveFromServer)

        val profilesPayload = """
            {
              "data": [
                {
                  "KodeEmiten": "FORE",
                  "NamaEmiten": "Fore Kopi Indonesia Tbk"
                }
              ]
            }
        """.trimIndent()
        val parsedProfile = MarketDataService.parseIdxOfficialStocksJson(profilesPayload)
        assertEquals(1, parsedProfile.size)
        assertEquals("FORE", parsedProfile[0].ticker)
        assertEquals("Fore Kopi Indonesia Tbk", parsedProfile[0].companyName)
        assertEquals(0.0, parsedProfile[0].idrPrice, 0.001)
    }

    @Test
    fun testParseBibitProductsJsonHandlesLatestNavShariaIntAndStringManager() {
        val bibitJson = """
            {
              "data": {
                "items": [
                  {
                    "id": 4123,
                    "symbol": "TDTSKA",
                    "name": "Trimegah Dana Tetap Syariah Kelas A",
                    "investment_manager": "PT Trimegah Asset Management",
                    "type": "Fixed Income",
                    "latest_nav": 1551.45,
                    "latest_nav_date": "2026-12-17",
                    "sharia": 1,
                    "return": { "1y": 7.12 }
                  },
                  {
                    "id": 4890,
                    "symbol": "GSKHO",
                    "name": "Grow SRI KEHATI Kelas O",
                    "investment_manager": { "name": "PT Grow Investments Indonesia" },
                    "type": "Equity",
                    "latest_nav": 919.20,
                    "latest_nav_date": "2026-12-17",
                    "sharia": 0,
                    "1y": 4.85
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = MarketDataService.parseBibitProductsJson(bibitJson)
        assertEquals(2, parsed.size)

        val trimegah = parsed[0]
        assertEquals("4123", trimegah.productId)
        assertEquals("TDTSKA", trimegah.productCode)
        assertEquals("PT Trimegah Asset Management", trimegah.investmentManager)
        assertEquals(InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP, trimegah.assetType)
        assertEquals(1551.45, trimegah.navPrice, 0.001)
        assertEquals("2026-12-17", trimegah.navDateLabel)
        assertEquals(7.12, trimegah.return1YPercent, 0.001)
        assertTrue(trimegah.isSyariah)
        assertTrue(trimegah.isLiveFromServer)

        val grow = parsed[1]
        assertEquals("PT Grow Investments Indonesia", grow.investmentManager)
        assertEquals(InvestmentAssetType.REKSADANA_SAHAM, grow.assetType)
        assertEquals(919.20, grow.navPrice, 0.001)
        assertTrue(!grow.isSyariah)
        assertTrue(grow.isLiveFromServer)
    }

    @Test
    fun testParseBibitChartLatestNavJsonExtractsMostRecentNav() {
        val chartJson = """
            {
              "data": {
                "chart": [
                  { "date": "2026-12-15", "nav": 914.10 },
                  { "date": "2026-12-16", "nav": 917.55 },
                  { "date": "2026-12-17", "nav": 919.20 }
                ]
              }
            }
        """.trimIndent()

        val latest = MarketDataService.parseBibitChartLatestNavJson(chartJson)
        assertTrue(latest != null)
        assertEquals(919.20, latest!!.first, 0.001)
        assertEquals("2026-12-17", latest.second)
    }

    @Test
    fun testParseRisanReksadanaJsonMarksStaleSnapshotAsNonLive() {
        val staleJson = """
            [
              {
                "code": "OLD123",
                "name": "Trimegah Dana Tetap Syariah Kelas A",
                "manager": "PT Trimegah Asset Management",
                "type": "Fixed Income",
                "nav": 1120.50,
                "date": "2020-08-14"
              }
            ]
        """.trimIndent()

        val parsed = MarketDataService.parseRisanReksadanaJson(staleJson)
        assertEquals(1, parsed.size)
        assertTrue("Stale 2020 snapshot must NOT be marked live", !parsed[0].isLiveFromServer)
        assertTrue(parsed[0].navDateLabel.startsWith("Arsip "))
    }

    @Test
    fun testFindBestMutualFundMatchRespectsPrefixesAndShareClasses() {
        val candidates = listOf(
            com.example.util.LiveMutualFundProduct(
                productId = "PD101",
                productCode = "TDTSKB",
                name = "Reksa Dana Syariah Trimegah Dana Tetap Syariah - Kelas B",
                investmentManager = "PT Trimegah Asset Management",
                assetType = InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP,
                isSyariah = true,
                navPrice = 1410.25,
                navDateLabel = "2026-12-17",
                isLiveFromServer = true
            ),
            com.example.util.LiveMutualFundProduct(
                productId = "PD102",
                productCode = "TDTSKA",
                name = "Reksa Dana Syariah Trimegah Dana Tetap Syariah - Kelas A",
                investmentManager = "PT Trimegah Asset Management",
                assetType = InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP,
                isSyariah = true,
                navPrice = 1551.45,
                navDateLabel = "2026-12-17",
                isLiveFromServer = true
            )
        )

        val matchedA = MarketDataService.findBestMutualFundMatch(
            targetName = "Trimegah Dana Tetap Syariah Kelas A",
            targetCode = "",
            targetId = "",
            candidates = candidates
        )
        assertTrue(matchedA != null)
        assertEquals("TDTSKA", matchedA?.productCode)
        assertEquals(1551.45, matchedA?.navPrice ?: 0.0, 0.001)

        // Requesting Kelas O must NOT wrongly match Kelas A or Kelas B
        val matchedO = MarketDataService.findBestMutualFundMatch(
            targetName = "Trimegah Dana Tetap Syariah Kelas O",
            targetCode = "",
            targetId = "",
            candidates = candidates
        )
        assertEquals(null, matchedO)
    }

    @Test
    fun testParseRealPasardanaFundAndStockSchemas() {
        val realFundJson = """
            [
              {
                "Id": 4406,
                "Name": "Trimegah Dana Tetap Syariah Kelas A",
                "InvestmentManagerName": "Trimegah Asset Management, PT",
                "Type": 2,
                "Currency": 0,
                "Sharia": true,
                "NetAssetValue": 1544.7855,
                "YearlyReturn": 0.02327,
                "LastUpdate": "2026-12-17T00:00:00",
                "ConservativeCategory": "Pendapatan Tetap"
              },
              {
                "Id": 5431,
                "Name": "Grow Sri Kehati Kelas O",
                "InvestmentManagerName": "Grow Investments Indonesia, PT",
                "Type": 1,
                "Currency": 0,
                "Sharia": false,
                "NetAssetValue": 869.7,
                "YearlyReturn": -0.2037,
                "LastUpdate": "2026-12-17T00:00:00",
                "ConservativeCategory": "Indeks"
              },
              {
                "Id": 2058,
                "Name": "Sucorinvest Money Market Fund",
                "InvestmentManagerName": "Sucorinvest Asset Management, PT",
                "Type": 3,
                "Currency": 0,
                "Sharia": false,
                "NetAssetValue": 2009.75,
                "YearlyReturn": 0.03973,
                "LastUpdate": "2026-12-17T00:00:00"
              }
            ]
        """.trimIndent()

        val parsedFunds = MarketDataService.parsePasardanaFundsJson(realFundJson)
        assertEquals(3, parsedFunds.size)

        val trimegah = parsedFunds[0]
        assertEquals(1544.7855, trimegah.navPrice, 0.0001)
        assertEquals("2026-12-17", trimegah.navDateLabel)
        assertEquals(InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP, trimegah.assetType)
        assertEquals(2.327, trimegah.return1YPercent, 0.001)
        assertTrue(trimegah.isSyariah)
        assertTrue(trimegah.isLiveFromServer)

        val grow = parsedFunds[1]
        assertEquals(869.7, grow.navPrice, 0.001)
        assertEquals(InvestmentAssetType.REKSADANA_SAHAM, grow.assetType)
        assertEquals(-20.37, grow.return1YPercent, 0.001)

        val sucor = parsedFunds[2]
        assertEquals(2009.75, sucor.navPrice, 0.001)
        assertEquals(InvestmentAssetType.REKSADANA_PASAR_UANG, sucor.assetType)

        val realStockJson = """
            [
              {
                "Id": 1407,
                "Name": "Adaro Andalan Indonesia Tbk.",
                "Code": "AADI",
                "Last": 9025.0,
                "PrevClosingPrice": 8925.0,
                "AdjustedClosingPrice": 9025.0,
                "OneDay": 0.01120448
              }
            ]
        """.trimIndent()

        val parsedStocks = MarketDataService.parsePasardanaStocksJson(realStockJson)
        assertEquals(1, parsedStocks.size)
        assertEquals("AADI", parsedStocks[0].ticker)
        assertEquals(9025.0, parsedStocks[0].idrPrice, 0.01)
        assertEquals(((9025.0 - 8925.0) / 8925.0) * 100.0, parsedStocks[0].changePercent, 0.001)
        assertTrue(parsedStocks[0].isLiveFromServer)
    }
}


