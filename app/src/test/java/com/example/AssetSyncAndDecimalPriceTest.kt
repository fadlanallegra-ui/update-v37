package com.example

import androidx.compose.ui.text.AnnotatedString
import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.AssetRecord
import com.example.data.model.InvestmentAssetType
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import com.example.data.repository.FinanceRepository
import com.example.util.CurrencyHelper
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInput
import com.example.util.parseDecimalPriceInputOrNull
import com.example.util.sanitizeDecimalPriceInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetSyncAndDecimalPriceTest {

    @Test
    fun testDecimalPriceSanitizeParseAndFormat() {
        assertEquals("1234,56", sanitizeDecimalPriceInput("1234,56"))
        assertEquals("1234,56", sanitizeDecimalPriceInput("1234.56"))
        assertEquals("1234,56", sanitizeDecimalPriceInput("1.234,56"))
        assertEquals("0,0025", sanitizeDecimalPriceInput("0,0025"))
        assertEquals(",5", sanitizeDecimalPriceInput(".5"))

        assertEquals(1234.56, parseDecimalPriceInput("1234,56"), 0.0001)
        assertEquals(0.5, parseDecimalPriceInput(",5"), 0.0001)
        assertEquals(0.0, parseDecimalPriceInput(""), 0.0001)
        assertNull(parseDecimalPriceInputOrNull(""))
        assertNull(parseDecimalPriceInputOrNull(","))

        assertEquals("1234,56", formatDoubleToDecimalInput(1234.56))
        assertEquals("1500", formatDoubleToDecimalInput(1500.0))
        assertEquals("", formatDoubleToDecimalInput(0.0))

        assertEquals("Rp1.234,56", CurrencyHelper.formatUnitPrice(1234.56))
        assertEquals("Rp1.500", CurrencyHelper.formatUnitPrice(1500.0))
        assertEquals("$ 123,45", CurrencyHelper.formatUnitPrice(123.45, currency = "USD"))
    }

    @Test
    fun testDecimalVisualTransformationAndOffsets() {
        val tf = ThousandsSeparatorVisualTransformation('.')
        val result = tf.filter(AnnotatedString("123456,78"))
        assertEquals("123.456,78", result.text.text)

        val mapping = result.offsetMapping
        for (i in 0..9) {
            val t = mapping.originalToTransformed(i)
            assertTrue(t in 0..result.text.text.length)
        }
        for (i in 0..result.text.text.length) {
            val o = mapping.transformedToOriginal(i)
            assertTrue(o in 0..9)
        }
        assertEquals(10, mapping.originalToTransformed(9))
        assertEquals(9, mapping.transformedToOriginal(10))
    }

    @Test
    fun testDeleteAssetRecordRemovesLinkedTransactionAndRevertsWallet() {
        val repo = FinanceRepository()
        val walletName = "BCA Test"
        repo.addWallet(AccountWallet(name = walletName, balance = 10_000_000.0))
        val asset = AssetItem(id = "asset_sync_1", name = "Saham BBCA", assetType = "Saham", value = 0.0)
        repo.addAsset(asset)

        val rec = AssetRecord(
            id = "rec_sync_1",
            assetId = asset.id,
            tag = "Buy",
            isIncrease = true,
            amount = 2_000_000.0,
            sourceWalletName = walletName,
            date = "17 Des 2026",
            time = "10:00",
            note = "Beli BBCA",
            lotCount = 2.0,
            pricePerUnit = 10_000.5
        )
        repo.addAssetRecord(asset.id, rec, updateWalletBalance = true)

        assertEquals(8_000_000.0, repo.wallets.value.first { it.name == walletName }.balance, 0.01)
        assertTrue(repo.transactions.value.any { it.id == "asset_rec_rec_sync_1" })

        // Deleting record in asset detail must delete the linked transaction in menu transaksi
        repo.deleteAssetRecord(asset.id, rec.id, revertWalletBalance = true)

        assertFalse(repo.transactions.value.any { it.id == "asset_rec_rec_sync_1" })
        assertEquals(10_000_000.0, repo.wallets.value.first { it.name == walletName }.balance, 0.01)
    }

    @Test
    fun testDeleteTxPrefixedAssetRecordRemovesOriginalTransaction() {
        val repo = FinanceRepository()
        val walletName = "Mandiri Test"
        repo.addWallet(AccountWallet(name = walletName, balance = 5_000_000.0))
        val asset = AssetItem(id = "asset_sync_2", name = "Emas Antam", assetType = "Emas", value = 0.0)
        repo.addAsset(asset)

        val tx = Transaction(
            id = "orig_tx_123",
            title = "Beli Emas",
            category = "Investasi",
            amount = 1_500_000.0,
            type = TransactionType.TRANSFER,
            accountName = walletName,
            toAccountName = asset.name,
            dayOfMonth = 17,
            monthIndex = 12,
            year = 2026,
            targetAssetId = asset.id,
            targetAssetName = asset.name
        )
        repo.addTransaction(tx)
        assertTrue(repo.transactions.value.any { it.id == "orig_tx_123" })
        assertTrue(repo.assets.value.first { it.id == asset.id }.records.any { it.id == "tx_orig_tx_123" })

        repo.deleteAssetRecord(asset.id, "tx_orig_tx_123", revertWalletBalance = true)

        assertFalse(repo.transactions.value.any { it.id == "orig_tx_123" })
        assertTrue(repo.assets.value.first { it.id == asset.id }.records.none { it.id == "tx_orig_tx_123" })
        assertEquals(5_000_000.0, repo.wallets.value.first { it.name == walletName }.balance, 0.01)
    }

    @Test
    fun testInvestmentFractionalPriceAndBulkDeleteTradeSyncsTransactions() {
        val repo = FinanceRepository()
        val walletName = "Jago Test"
        repo.addWallet(AccountWallet(name = walletName, balance = 5_000_000.0))

        val assetId = repo.addInvestmentAsset(
            asset = com.example.data.model.InvestmentAsset(
                name = "Solana",
                assetType = InvestmentAssetType.CRYPTO,
                ticker = "SOL",
                quantity = 2.0,
                averageBuyPrice = 1_234_567.75,
                currentPrice = 1_234_567.75
            ),
            deductFromWalletName = walletName,
            tradeNote = "Entry fraksional"
        )
        val savedAsset = repo.investmentAssets.value.first { it.id == assetId }
        assertEquals(1_234_567.75, savedAsset.averageBuyPrice, 0.001)
        val trade = repo.investmentTrades.value.first { it.assetId == assetId }
        assertTrue(repo.transactions.value.any { it.id == trade.linkedTxId })

        repo.bulkDeleteInvestmentTrades(setOf(trade.id))
        assertFalse(repo.transactions.value.any { it.id == trade.linkedTxId })
        assertEquals(5_000_000.0, repo.wallets.value.first { it.name == walletName }.balance, 0.01)
    }
}
